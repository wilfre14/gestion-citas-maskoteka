import json
import boto3
from decimal import Decimal
from datetime import datetime, timezone
from botocore.exceptions import ClientError


def enc(o):
    if isinstance(o, Decimal):
        return int(o) if o % 1 == 0 else float(o)
    raise TypeError(f"Tipo no serializable: {type(o).__name__}")


def response(code, body=None):
    r = {
        "statusCode": code,
        "headers": {"Content-Type": "application/json"}
    }

    if body is not None:
        r["body"] = json.dumps(body, default=enc)

    return r


def body(event):
    return json.loads(
        event.get('body') or "{}",
        parse_float=Decimal,
        parse_int=Decimal
    )


dynamodb = boto3.resource('dynamodb')
table = dynamodb.Table('mascotas')


def lambda_handler(event, context):
    try:
        mascota_id = (event.get('pathParameters') or {}).get('id')
        d = body(event)

        if not mascota_id:
            return response(400, {
                'success': False,
                'message': 'Debe proporcionar el ID de la mascota'
            })

        allowed = [
            'nombre', 'especie', 'raza',
            'edad', 'sexo', 'peso'
        ]

        vals = {
            k: d[k] for k in allowed if k in d
        }

        if not vals:
            return response(400, {
                'success': False,
                'message': 'No hay datos para actualizar'
            })

        names = {}
        values = {}
        sets = []

        for k, v in vals.items():
            names['#' + k] = k
            values[':' + k] = v
            sets.append('#' + k + ' = :' + k)

        r = table.update_item(
            Key={'id_mascota': mascota_id},
            UpdateExpression='SET ' + ', '.join(sets),
            ExpressionAttributeNames=names,
            ExpressionAttributeValues=values,
            ConditionExpression='attribute_exists(id_mascota)',
            ReturnValues='ALL_NEW'
        )

        return response(200, {
            'success': True,
            'message': 'Mascota actualizada correctamente',
            'data': r['Attributes']
        })

    except ClientError as e:
        if e.response['Error']['Code'] == 'ConditionalCheckFailedException':
            return response(404, {
                'success': False,
                'message': 'No se encontró la mascota'
            })

        return response(500, {
            'success': False,
            'error': e.response['Error']['Message']
        })

    except Exception as e:
        return response(500, {
            'success': False,
            'error': str(e)
        })
