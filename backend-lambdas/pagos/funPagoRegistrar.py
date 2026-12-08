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
table=dynamodb.Table('pagos')

def lambda_handler(event, context):
    try:
        import uuid
        from decimal import Decimal
        d=body(event); req=['id_cita','id_usuario','monto','metodo']; missing=[k for k in req if d.get(k) is None or d.get(k)=='']
        if missing: return response(400,{'success':False,'message':'Faltan campos obligatorios','fields':missing})
        item={'id_pago':str(uuid.uuid4()),'id_cita':d['id_cita'],'id_usuario':d['id_usuario'],'monto':Decimal(str(d['monto'])),'metodo':d['metodo'],'estado':'registrado','referencia':str(uuid.uuid4()),'fecha_pago':now()}
        table.put_item(Item=item,ConditionExpression='attribute_not_exists(id_pago)')
        return response(201,{'success':True,'message':'Pago registrado correctamente','data':item})
    except Exception as e: return response(500,{'success':False,'error':str(e)})
