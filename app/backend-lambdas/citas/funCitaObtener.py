import json
import boto3
from decimal import Decimal
from boto3.dynamodb.conditions import Attr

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
tabla_citas = dynamodb.Table("citas")
tabla_disponibilidad = dynamodb.Table("disponibilidad")

def lambda_handler(event, context):
    try:
        params = event.get("pathParameters") or {}
        id_cita = params.get("id")

        if not id_cita:
            return response(400, {
                "success": False,
                "message": "Falta el ID de la cita"
            })

        # Buscar la cita
        resultado = tabla_citas.get_item(
            Key={"id_cita": id_cita}
        )

        cita = resultado.get("Item")

        if not cita:
            return response(404, {
                "success": False,
                "message": "Cita no encontrada"
            })

        # Obtener nombre del veterinario
        if not cita.get("nombre_veterinario"):
            filtros = [
                Attr("id_veterinario").eq(cita.get("id_veterinario", "")),
                Attr("fecha").eq(cita.get("fecha", "")),
                Attr("hora").eq(cita.get("hora", ""))
            ]

            filtro = filtros[0] & filtros[1] & filtros[2]

            if cita.get("sede"):
                filtro = filtro & Attr("sede").eq(cita["sede"])

            resultado_disp = tabla_disponibilidad.scan(
                FilterExpression=filtro
            )

            horarios = resultado_disp.get("Items", [])

            if horarios:
                cita["nombre_veterinario"] = horarios[0].get(
                    "nombre_veterinario", ""
                )

        return response(200, {
            "success": True,
            "message": "Cita encontrada correctamente",
            "data": cita
        })

    except Exception as e:
        return response(500, {
            "success": False,
            "error": str(e)
        })
