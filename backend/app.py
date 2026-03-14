"""
Backend REST en Python (Flask) para Inventory Management.
Base de datos: MySQL (inventario). El frontend Java consume estas APIs en localhost:8080.
"""
import json
from contextlib import contextmanager
from datetime import date

import mysql.connector
from flask import Flask, request, jsonify

import config

app = Flask(__name__)


@contextmanager
def get_db():
    conn = mysql.connector.connect(
        host=config.MYSQL_HOST,
        port=config.MYSQL_PORT,
        user=config.MYSQL_USER,
        password=config.MYSQL_PASSWORD,
        database=config.MYSQL_DATABASE,
    )
    try:
        yield conn
        conn.commit()
    except Exception:
        conn.rollback()
        raise
    finally:
        conn.close()


def _n(s):
    return s if s is not None else ""


# ---------- Product types ----------
@app.route("/api/product-types", methods=["GET"])
def list_product_types():
    with get_db() as conn:
        cur = conn.cursor(dictionary=True)
        cur.execute("SELECT id, name FROM product_type ORDER BY name")
        rows = cur.fetchall()
    return jsonify(rows)


@app.route("/api/product-types", methods=["POST"])
def add_product_type():
    body = request.get_json() or {}
    name = body.get("name") or ""
    with get_db() as conn:
        cur = conn.cursor()
        cur.execute("INSERT INTO product_type (name) VALUES (%s)", (name,))
    return "", 201


@app.route("/api/product-types/<int:id_>", methods=["DELETE"])
def delete_product_type(id_):
    with get_db() as conn:
        cur = conn.cursor()
        cur.execute("DELETE FROM product_type WHERE id = %s", (id_,))
    return jsonify({"ok": True}), 200


# ---------- Categories ----------
@app.route("/api/categories", methods=["GET"])
def list_categories():
    with get_db() as conn:
        cur = conn.cursor(dictionary=True)
        cur.execute("SELECT id, name FROM category ORDER BY name")
        rows = cur.fetchall()
    return jsonify(rows)


@app.route("/api/categories", methods=["POST"])
def add_category():
    body = request.get_json() or {}
    name = body.get("name") or ""
    with get_db() as conn:
        cur = conn.cursor()
        cur.execute("INSERT INTO category (name) VALUES (%s)", (name,))
    return "", 201


@app.route("/api/categories/<int:id_>", methods=["DELETE"])
def delete_category(id_):
    with get_db() as conn:
        cur = conn.cursor()
        cur.execute("DELETE FROM category WHERE id = %s", (id_,))
    return jsonify({"ok": True}), 200


# ---------- Vendors ----------
@app.route("/api/vendors", methods=["GET"])
def list_vendors():
    with get_db() as conn:
        cur = conn.cursor(dictionary=True)
        cur.execute("SELECT id, name, contact, phone FROM vendor ORDER BY name")
        rows = cur.fetchall()
    return jsonify(rows)


@app.route("/api/vendors", methods=["POST"])
def add_vendor():
    body = request.get_json() or {}
    name = body.get("name") or ""
    contact = body.get("contact") or ""
    phone = body.get("phone") or ""
    with get_db() as conn:
        cur = conn.cursor()
        cur.execute(
            "INSERT INTO vendor (name, contact, phone) VALUES (%s, %s, %s)",
            (name, contact, phone),
        )
    return "", 201


@app.route("/api/vendors/<int:id_>", methods=["DELETE"])
def delete_vendor(id_):
    with get_db() as conn:
        cur = conn.cursor()
        cur.execute("DELETE FROM vendor WHERE id = %s", (id_,))
    return jsonify({"ok": True}), 200


# ---------- Purchases ----------
@app.route("/api/purchases", methods=["GET"])
def list_purchases():
    sql = """
        SELECT p.id, v.name AS vendor_name, p.purchase_date, p.description
        FROM purchase p
        LEFT JOIN vendor v ON p.vendor_id = v.id
        ORDER BY p.purchase_date DESC
    """
    with get_db() as conn:
        cur = conn.cursor(dictionary=True)
        cur.execute(sql)
        rows = cur.fetchall()
    out = []
    for r in rows:
        d = r.get("purchase_date")
        out.append({
            "id": r["id"],
            "vendorName": _n(r.get("vendor_name")),
            "purchaseDate": d.isoformat() if isinstance(d, date) else _n(d),
            "description": _n(r.get("description")),
        })
    return jsonify(out)


@app.route("/api/purchases", methods=["POST"])
def add_purchase():
    body = request.get_json() or {}
    vendor_id = int(body.get("vendorId") or 0)
    purchase_date = body.get("purchaseDate") or ""
    description = body.get("description") or ""
    with get_db() as conn:
        cur = conn.cursor()
        cur.execute(
            "INSERT INTO purchase (vendor_id, purchase_date, description) VALUES (%s, %s, %s)",
            (vendor_id, purchase_date, description),
        )
    return "", 201


@app.route("/api/purchases/<int:id_>", methods=["DELETE"])
def delete_purchase(id_):
    with get_db() as conn:
        cur = conn.cursor()
        cur.execute("DELETE FROM purchase WHERE id = %s", (id_,))
    return jsonify({"ok": True}), 200


# ---------- Products ----------
@app.route("/api/products", methods=["GET"])
def list_products():
    with get_db() as conn:
        cur = conn.cursor(dictionary=True)
        cur.execute("SELECT id, serialNumber, statusType FROM product ORDER BY id DESC")
        rows = cur.fetchall()
    out = [
        {"id": r["id"], "serialNumber": _n(r.get("serialNumber")), "statusType": _n(r.get("statusType"))}
        for r in rows
    ]
    return jsonify(out)


@app.route("/api/products", methods=["POST"])
def add_product():
    body = request.get_json() or {}
    serial = body.get("serialNumber") or ""
    status_type = body.get("statusType") or ""
    with get_db() as conn:
        cur = conn.cursor()
        cur.execute(
            "INSERT INTO product (serialNumber, statusType) VALUES (%s, %s)",
            (serial, status_type),
        )
    return "", 201


@app.route("/api/products/<int:id_>", methods=["DELETE"])
def delete_product(id_):
    with get_db() as conn:
        cur = conn.cursor()
        cur.execute("DELETE FROM product WHERE id = %s", (id_,))
    return jsonify({"ok": True}), 200


# ---------- Dashboard ----------
@app.route("/api/dashboard/counts", methods=["GET"])
def dashboard_counts():
    with get_db() as conn:
        cur = conn.cursor(dictionary=True)
        cur.execute("SELECT COUNT(*) AS c FROM product")
        total_products = cur.fetchone()["c"]
        cur.execute("SELECT COUNT(*) AS c FROM product WHERE statusType = 'Disponible'")
        available = cur.fetchone()["c"]
        cur.execute("SELECT COUNT(*) AS c FROM product WHERE statusType = 'Asignado'")
        assigned = cur.fetchone()["c"]
        cur.execute("SELECT COUNT(*) AS c FROM product WHERE statusType = 'Mantenimiento'")
        maintenance = cur.fetchone()["c"]
        cur.execute("SELECT COUNT(*) AS c FROM vendor")
        total_vendors = cur.fetchone()["c"]
    return jsonify({
        "totalProducts": total_products,
        "available": available,
        "assigned": assigned,
        "maintenance": maintenance,
        "totalVendors": total_vendors,
    })


@app.route("/api/dashboard/recent", methods=["GET"])
def dashboard_recent():
    with get_db() as conn:
        cur = conn.cursor(dictionary=True)
        cur.execute(
            "SELECT id, serialNumber, statusType FROM product ORDER BY id DESC LIMIT 20"
        )
        rows = cur.fetchall()
    out = [
        {"id": r["id"], "serialNumber": _n(r.get("serialNumber")), "statusType": _n(r.get("statusType"))}
        for r in rows
    ]
    return jsonify(out)


@app.route("/api/dashboard/activity", methods=["GET"])
def dashboard_activity():
    with get_db() as conn:
        cur = conn.cursor(dictionary=True)
        cur.execute(
            "SELECT id, serialNumber, statusType FROM product ORDER BY id DESC LIMIT 5"
        )
        rows = cur.fetchall()
    lines = [
        f"Producto #{r['id']} — {_n(r.get('serialNumber'))} ({_n(r.get('statusType'))})"
        for r in rows
    ]
    return jsonify(lines)


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=8080, debug=False)
