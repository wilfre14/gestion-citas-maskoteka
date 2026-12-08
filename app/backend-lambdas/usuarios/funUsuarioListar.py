import json
import boto3
from boto3.dynamodb.conditions import Attr


def response(code, body=None):
    r = {
        "statusCode": code,
        "headers": {
            "Content-Type": "application/json"
        }
    }

    if body is not None:
        r["body"] = json.dumps(body)

    return r


dynamodb = boto3.resource('dynamodb')
table = dynamodb.Table('usuarios')


def lambda_handler(event, context):
    try:
        usuarios = []
        scan_kwargs = {}

        while True:
            result = table.scan(**scan_kwargs)

            for item in result.get('Items', []):
                # No devolver la contraseña
                item.pop('clave', None)
                usuarios.append(item)

            # Revisar si existen más páginas
            if 'LastEvaluatedKey' not in result:
                break

            scan_kwargs['ExclusiveStartKey'] = result['LastEvaluatedKey']

        return response(200, {
            "success": True,
            "message": "Usuarios consultados correctamente",
            "data": usuarios,
            "count": len(usuarios)
        })

    except Exception as e:
        return response(500, {
            "success": False,
            "error": str(e)
        })
