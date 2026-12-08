import json
import os
import uuid
from datetime import datetime, timezone
from decimal import Decimal
import boto3

dynamodb = boto3.resource('dynamodb')
TABLE_NAME = os.environ.get('TABLE_NAME', 'usuarios')
table = dynamodb.Table(TABLE_NAME)


class DecimalEncoder(json.JSONEncoder):
    def default(self, obj):
        if isinstance(obj, Decimal):
            return int(obj) if obj % 1 == 0 else float(obj)
        return super(DecimalEncoder, self).default(obj)


def get_timestamp():
    return datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%S.%f')[:-3] + 'Z'


def build_response(status_code, body=None):
    response = {
        'statusCode': status_code,
        'headers': {
            'Content-Type': 'application/json'
        }
    }

    if body is not None:
        response['body'] = json.dumps(body, cls=DecimalEncoder)

    return response


def lambda_handler(event, context):
    try:
        data = json.loads(event.get('body') or '{}')

        usuario = {
            'id': str(uuid.uuid4()),
            'nombre': data['nombre'],
            'apellido': data['apellido'],
            'correo': data['correo'],
            'clave': data['clave'],
            'telefono': data['telefono'],
            'fecha_registro': get_timestamp()
        }

        table.put_item(Item=usuario)

        return build_response(201, {
            'success': True,
            'message': 'Usuario registrado correctamente',
            'data': {
                'id': usuario['id'],
                'nombre': usuario['nombre'],
                'apellido': usuario['apellido'],
                'correo': usuario['correo'],
                'telefono': usuario['telefono']
            },
            'timestamp': get_timestamp()
        })

    except KeyError as e:
        return build_response(400, {
            'success': False,
            'message': f'Falta el campo obligatorio: {str(e)}',
            'timestamp': get_timestamp()
        })

    except Exception as e:
        return build_response(500, {
            'success': False,
            'error': str(e),
            'timestamp': get_timestamp()
        })
