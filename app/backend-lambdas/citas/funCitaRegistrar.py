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
        d=body(event); req=['id_usuario','id_mascota','id_servicio','fecha','hora']; missing=[k for k in req if not d.get(k)]
        if missing: return response(400,{'success':False,'message':'Faltan campos obligatorios','fields':missing})
        import uuid
        item={'id_cita':str(uuid.uuid4()),'id_usuario':d['id_usuario'],'id_mascota':d['id_mascota'],'id_servicio':d['id_servicio'],'id_veterinario':d.get('id_veterinario',''),'fecha':d['fecha'],'hora':d['hora'],'sede':d.get('sede',''),'estado':'pendiente','monto':d.get('monto'),'fecha_registro':now()}
        table.put_item(Item=item,ConditionExpression='attribute_not_exists(id_cita)')
        return response(201,{'success':True,'message':'Cita registrada correctamente','data':item})
    except Exception as e: return response(500,{'success':False,'error':str(e)})
