import json
import boto3
from decimal import Decimal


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


dynamodb = boto3.resource('dynamodb')
table = dynamodb.Table('disponibilidad')


def lambda_handler(event, context):
    try:
        from boto3.dynamodb.conditions import Attr

        p = event.get('queryStringParameters') or {}

        filtros = [
            Attr(k).eq(p[k])
            for k in ['id_veterinario', 'fecha', 'sede', 'estado']
            if p.get(k)
        ]

        kwargs = {}

        if filtros:
            filtro = filtros[0]
            for f in filtros[1:]:
                filtro = filtro & f

            kwargs['FilterExpression'] = filtro

        items = []

        while True:
            result = table.scan(**kwargs)
            items.extend(result.get('Items', []))

            if 'LastEvaluatedKey' not in result:
                break

            kwargs['ExclusiveStartKey'] = result['LastEvaluatedKey']

        return response(200, {
            'success': True,
            'message': 'Disponibilidad consultada correctamente',
            'data': items,
            'count': len(items)
        })

    except Exception as e:
        return response(500, {
            'success': False,
            'error': str(e)
        })
