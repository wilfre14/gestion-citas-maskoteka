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

dynamodb = boto3.resource("dynamodb")
table = dynamodb.Table("pagos")

def lambda_handler(event, context):
    try:
        resultado = table.scan()
        pagos = resultado.get("Items", [])

        # Obtener los registros restantes si hay más de una página
        while "LastEvaluatedKey" in resultado:
            resultado = table.scan(
                ExclusiveStartKey=resultado["LastEvaluatedKey"]
            )
            pagos.extend(resultado.get("Items", []))

        return response(200, {
            "success": True,
            "message": "Pagos listados correctamente",
            "count": len(pagos),
            "data": pagos
        })

    except Exception as e:
        return response(500, {
            "success": False,
            "error": str(e)
        })
