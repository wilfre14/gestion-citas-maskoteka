import json
import boto3
from datetime import datetime, timezone

dynamodb = boto3.resource('dynamodb')
table = dynamodb.Table('usuarios')


def build_response(status_code, body):
    return {
        'statusCode': status_code,
        'headers': {
            'Content-Type': 'application/json'
        },
        'body': json.dumps(body)
    }


def lambda_handler(event, context):
    try:
        path_parameters = event.get('pathParameters') or {}
        usuario_id = path_parameters.get('id')

        if not usuario_id:
            return build_response(400, {
                'success': False,
                'message': 'Debe proporcionar el ID del usuario'
            })

        data = json.loads(event.get('body') or '{}')

        campos = ['nombre', 'apellido', 'correo', 'telefono']
        valores = {campo: data[campo] for campo in campos if campo in data}

        if not valores:
            return build_response(400, {
                'success': False,
                'message': 'No hay datos para actualizar'
            })

        expresiones = []
        nombres = {}
        atributos = {}

        for campo, valor in valores.items():
            expresiones.append(f'#{campo} = :{campo}')
            nombres[f'#{campo}'] = campo
            atributos[f':{campo}'] = valor

        expresiones.append('#fecha_actualizacion = :fecha')
        nombres['#fecha_actualizacion'] = 'fecha_actualizacion'
        atributos[':fecha'] = datetime.now(timezone.utc).isoformat()

        response = table.update_item(
            Key={'id': usuario_id},
            UpdateExpression='SET ' + ', '.join(expresiones),
            ExpressionAttributeNames=nombres,
            ExpressionAttributeValues=atributos,
            ConditionExpression='attribute_exists(id)',
            ReturnValues='ALL_NEW'
        )

        usuario = response['Attributes']

        return build_response(200, {
            'success': True,
            'message': 'Usuario actualizado correctamente',
            'data': {
                'id': usuario['id'],
                'nombre': usuario.get('nombre'),
                'apellido': usuario.get('apellido'),
                'correo': usuario.get('correo'),
                'telefono': usuario.get('telefono')
            }
        })

    except Exception as e:
        return build_response(500, {
            'success': False,
            'error': str(e)
        })
