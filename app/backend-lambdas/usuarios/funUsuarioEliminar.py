import json
import boto3
from botocore.exceptions import ClientError

def response(code, body=None):
    r = {
        "statusCode": code,
        "headers": {"Content-Type": "application/json"}
    }
    if body is not None:
        r["body"] = json.dumps(body)
    return r


dynamodb = boto3.resource('dynamodb')
table = dynamodb.Table('usuarios')


def lambda_handler(event, context):
    try:
        usuario_id = (event.get('pathParameters') or {}).get('id')

        if not usuario_id:
            return response(400, {
                "success": False,
                "message": "Debe proporcionar el ID del usuario"
            })

        result = table.delete_item(
            Key={"id": usuario_id},
            ConditionExpression="attribute_exists(id)",
            ReturnValues="ALL_OLD"
        )

        return response(200, {
            "success": True,
            "message": "Usuario eliminado correctamente",
            "data": result["Attributes"]
        })

    except ClientError as e:
        if e.response["Error"]["Code"] == "ConditionalCheckFailedException":
            return response(404, {
                "success": False,
                "message": "Usuario no encontrado"
            })

        return response(500, {
            "success": False,
            "error": e.response["Error"]["Message"]
        })

    except Exception as e:
        return response(500, {
            "success": False,
            "error": str(e)
        })
