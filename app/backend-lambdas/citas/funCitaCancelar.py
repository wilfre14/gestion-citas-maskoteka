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
table=dynamodb.Table('citas')

def lambda_handler(event, context):
    try:
        i=(event.get('pathParameters') or {}).get('id')
        if not i: return response(400,{'success':False,'message':'Debe proporcionar el ID de la cita'})
        r=table.update_item(Key={'id_cita':i},UpdateExpression='SET #e = :e',ExpressionAttributeNames={'#e':'estado'},ExpressionAttributeValues={':e':'cancelada'},ConditionExpression='attribute_exists(id_cita)',ReturnValues='ALL_NEW')
        return response(200,{'success':True,'message':'Cita cancelada correctamente','data':r['Attributes']})
    except Exception as e: return response(500,{'success':False,'error':str(e)})
