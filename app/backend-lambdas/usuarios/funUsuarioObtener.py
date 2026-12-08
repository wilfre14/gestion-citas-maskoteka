import json
import boto3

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

        response = table.get_item(
            Key={'id': usuario_id}
        )

        usuario = response.get('Item')

        if not usuario:
            return build_response(404, {
                'success': False,
                'message': 'Usuario no encontrado'
            })

        return build_response(200, {
            'success': True,
            'message': 'Usuario encontrado',
            'data': {
                'id': usuario['id'],
                'nombre': usuario['nombre'],
                'apellido': usuario['apellido'],
                'correo': usuario['correo'],
                'telefono': usuario['telefono']
            }
        })

    except Exception as e:
        return build_response(500, {
            'success': False,
            'error': str(e)
        })
