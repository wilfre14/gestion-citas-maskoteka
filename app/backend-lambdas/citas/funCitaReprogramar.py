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

def body(event):
    return json.loads(
        event.get("body") or "{}",
        parse_float=Decimal,
        parse_int=Decimal
    )

dynamodb = boto3.resource("dynamodb")
tabla_citas = dynamodb.Table("citas")
tabla_disponibilidad = dynamodb.Table("disponibilidad")

def lambda_handler(event, context):
    try:
        id_cita = (event.get("pathParameters") or {}).get("id")
        d = body(event)

        if not id_cita:
            return response(400, {
                "success": False,
                "message": "Debe proporcionar el ID de la cita"
            })

        # Buscar la cita actual
        resultado = tabla_citas.get_item(
            Key={"id_cita": id_cita}
        )
        cita = resultado.get("Item")

        if not cita:
            return response(404, {
                "success": False,
                "message": "Cita no encontrada"
            })

        allowed = ["fecha", "hora", "id_veterinario", "sede"]
        vals = {k: d[k] for k in allowed if k in d}

        if not vals:
            return response(400, {
                "success": False,
                "message": "No hay datos para reprogramar"
            })

        # Si se cambia el veterinario, validar su disponibilidad
        if "id_veterinario" in vals:
            fecha = vals.get("fecha", cita.get("fecha"))
            hora = vals.get("hora", cita.get("hora"))
            sede = vals.get("sede", cita.get("sede", ""))
            id_veterinario = vals["id_veterinario"]

            filtro = (
                Attr("id_veterinario").eq(id_veterinario) &
                Attr("fecha").eq(fecha) &
                Attr("hora").eq(hora) &
                Attr("estado").eq("disponible")
            )

            if sede:
                filtro = filtro & Attr("sede").eq(sede)

            resultado_disp = tabla_disponibilidad.scan(
                FilterExpression=filtro
            )

            horarios = resultado_disp.get("Items", [])

            if not horarios:
                return response(400, {
                    "success": False,
                    "message": "El veterinario seleccionado no tiene disponibilidad en ese horario"
                })

            vals["nombre_veterinario"] = horarios[0].get(
                "nombre_veterinario", ""
            )

        # Construir actualización
        names = {"#estado": "estado"}
        values = {":estado": "reprogramada"}
        sets = ["#estado = :estado"]

        for k, v in vals.items():
            names["#" + k] = k
            values[":" + k] = v
            sets.append("#" + k + " = :" + k)

        r = tabla_citas.update_item(
            Key={"id_cita": id_cita},
            UpdateExpression="SET " + ", ".join(sets),
            ExpressionAttributeNames=names,
            ExpressionAttributeValues=values,
            ConditionExpression="attribute_exists(id_cita)",
            ReturnValues="ALL_NEW"
        )

        return response(200, {
            "success": True,
            "message": "Cita reprogramada correctamente",
            "data": r["Attributes"]
        })

    except Exception as e:
        return response(500, {
            "success": False,
            "error": str(e)
        })
