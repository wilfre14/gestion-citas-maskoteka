import json
import boto3
from decimal import Decimal

def enc(o):
    if isinstance(o, Decimal): return int(o) if o % 1 == 0 else float(o)
    raise TypeError(f"Tipo no serializable: {type(o).__name__}")

def response(code, body=None):
    r={"statusCode":code,"headers":{"Content-Type":"application/json"}}
    if body is not None: r["body"]=json.dumps(body, default=enc)
    return r

def body(event):
    return json.loads(event.get("body") or "{}", parse_float=Decimal, parse_int=Decimal)

def now():
    from datetime import datetime, timezone
    return datetime.now(timezone.utc).isoformat()


dynamodb=boto3.resource('dynamodb')
table=dynamodb.Table('mascotas')

def lambda_handler(event, context):
    try:
        from boto3.dynamodb.conditions import Attr
        p=event.get('queryStringParameters') or {}; kw={}
        if p.get('id_usuario'): kw['FilterExpression']=Attr('id_usuario').eq(p['id_usuario'])
        items=[]; r=table.scan(**kw); items+=r.get('Items',[])
        while r.get('LastEvaluatedKey'):
            kw['ExclusiveStartKey']=r['LastEvaluatedKey']; r=table.scan(**kw); items+=r.get('Items',[])
        return response(200,{'success':True,'data':items,'count':len(items)})
    except Exception as e: return response(500,{'success':False,'error':str(e)})
