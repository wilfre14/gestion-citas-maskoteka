import json
import boto3
import uuid
from decimal import Decimal
from datetime import datetime, timezone


def enc(o):
    if isinstance(o, Decimal):
        return int(o) if o % 1 == 0 else float(o)
    raise TypeError(f"Tipo no serializable: {type(o).__name__}")


def response(code, body=None):
    r = {
        "statusCode": code,
        "headers": {
            "Content-Type": "application/json"
        }
    }

    if body is not None:
        r["body"] = json.dumps(body, default=enc)

    return r


def body(event):
    return json.loads(
        event.get("body") or "{}",
        parse_float=Decimal,
        parse_int=Decimal
    )


def now():
    return datetime.now(timezone.utc).isoformat()


dynamodb = boto3.resource('dynamodb')
table = dynamodb.Table('mascotas')


def lambda_handler(event, context):
    try:
        d = body(event)

        required = ['id_usuario', 'nombre', 'especie']
        missing = [k for k in required if not d.get(k)]

        if missing:
            return response(400, {
                'success': False,
                'message': 'Faltan campos obligatorios',
                'fields': missing
            })

        item = {
            'id_mascota': str(uuid.uuid4()),
            'id_usuario': d['id_usuario'],
            'nombre': d['nombre'],
            'especie': d['especie'],
            'raza': d.get('raza', ''),
            'edad': d.get('edad'),
            'sexo': d.get('sexo', ''),
            'peso': d.get('peso'),
            'fecha_registro': now()
        }

        # Evitar guardar campos opcionales vacíos
        item = {
            k: v for k, v in item.items()
            if v is not None
        }

        table.put_item(
            Item=item,
            ConditionExpression='attribute_not_exists(id_mascota)'
        )

        return response(201, {
            'success': True,
            'message': 'Mascota registrada correctamente',
            'data': item
        })

    except Exception as e:
        return response(500, {
            'success': False,
            'error': str(e)
        })
