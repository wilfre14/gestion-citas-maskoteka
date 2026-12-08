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
        data = json.loads(event.get('body') or '{}')

        correo = data['correo']
        clave = data['clave']

        response = table.scan(
            FilterExpression=boto3.dynamodb.conditions.Attr('correo').eq(correo)
        )

        usuarios = response.get('Items', [])

        if not usuarios:
            return build_response(404, {
                'success': False,
                'message': 'Usuario no encontrado'
            })

        usuario = usuarios[0]

        if usuario['clave'] != clave:
            return build_response(401, {
                'success': False,
                'message': 'Contraseña incorrecta'
            })

        return build_response(200, {
            'success': True,
            'message': 'Inicio de sesión correcto',
            'data': {
                'id': usuario['id'],
                'nombre': usuario['nombre'],
                'apellido': usuario['apellido'],
                'correo': usuario['correo'],
                'telefono': usuario['telefono']
            }
        })

    except KeyError as e:
        return build_response(400, {
            'success': False,
            'message': f'Falta el campo: {str(e)}'
        })

    except Exception as e:
        return build_response(500, {
            'success': False,
            'error': str(e)
        })
