package com.fiflip.backend.finance.application;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.UUID;

/**
 * Agrega, reemplaza o saca un movimiento de la lista "movements" del JSON de una operación, sin tocar
 * nada más. Cada movimiento lleva "id" (lo pone el backend al crearlo) y "createdBy" (el socio que lo
 * cargó; null si lo cargó el admin), que se conservan al editarlo.
 */
final class MovementEditor {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    static final String MOVEMENTS = "movements";

    private MovementEditor() {
    }

    static String add(String data, String movement, Long createdBy) {
        ObjectNode root = parseObject(data, "data");
        ObjectNode node = parseObject(movement, "movement");
        node.put("id", UUID.randomUUID().toString());
        putCreatedBy(node, createdBy);
        movements(root).add(node);
        return MAPPER.writeValueAsString(root);
    }

    static String replace(String data, String movementId, String movement) {
        ObjectNode root = parseObject(data, "data");
        ArrayNode list = movements(root);
        int index = indexOf(list, movementId);
        ObjectNode node = parseObject(movement, "movement");
        node.put("id", movementId);
        node.set("createdBy", list.get(index).get("createdBy"));
        list.set(index, node);
        return MAPPER.writeValueAsString(root);
    }

    static String remove(String data, String movementId) {
        ObjectNode root = parseObject(data, "data");
        ArrayNode list = movements(root);
        list.remove(indexOf(list, movementId));
        return MAPPER.writeValueAsString(root);
    }

    // El movimiento tal cual está guardado (tira MovementNotFound si no existe).
    static JsonNode find(String data, String movementId) {
        ArrayNode list = movements(parseObject(data, "data"));
        return list.get(indexOf(list, movementId));
    }

    // Pone un campo de texto en un movimiento sin tocar el resto.
    static String stamp(String data, String movementId, String field, String value) {
        ObjectNode root = parseObject(data, "data");
        ArrayNode list = movements(root);
        ((ObjectNode) list.get(indexOf(list, movementId))).put(field, value);
        return MAPPER.writeValueAsString(root);
    }

    // Un campo de texto de la raíz del JSON de la operación ("" si no está).
    static String text(String data, String field) {
        JsonNode node = parseObject(data, "data").get(field);
        return node == null || node.isNull() ? "" : node.asString().trim();
    }

    // null si no existe; el id del socio que lo cargó, o null si lo cargó el admin.
    static Long createdBy(String data, String movementId) {
        ArrayNode list = movements(parseObject(data, "data"));
        JsonNode createdBy = list.get(indexOf(list, movementId)).get("createdBy");
        return createdBy == null || createdBy.isNull() ? null : createdBy.asLong();
    }

    static boolean exists(String data, String movementId) {
        try {
            indexOf(movements(parseObject(data, "data")), movementId);
            return true;
        } catch (MovementNotFound e) {
            return false;
        }
    }

    // Al guardar la operación completa, el admin puede cambiar cualquier movimiento pero no "firmar"
    // como otro: los que ya existían conservan su createdBy y los nuevos llevan null.
    static String keepCreatedBy(String previousData, String newData) {
        ObjectNode previous = previousData == null ? MAPPER.createObjectNode() : parseObject(previousData, "data");
        ObjectNode root = parseObject(newData, "data");
        ArrayNode before = movements(previous);
        for (JsonNode movement : movements(root)) {
            if (!(movement instanceof ObjectNode node)) {
                throw new FinanceExceptions.BadRequest("Cada movimiento tiene que ser un objeto.");
            }
            JsonNode id = node.get("id");
            if (id == null || !id.isString() || id.asString().isBlank()) {
                node.put("id", UUID.randomUUID().toString());
                node.putNull("createdBy");
                continue;
            }
            JsonNode original = null;
            for (JsonNode candidate : before) {
                if (id.equals(candidate.get("id"))) {
                    original = candidate;
                    break;
                }
            }
            node.set("createdBy", original == null ? null : original.get("createdBy"));
            if (node.get("createdBy") == null) {
                node.putNull("createdBy");
            }
        }
        return MAPPER.writeValueAsString(root);
    }

    private static void putCreatedBy(ObjectNode node, Long createdBy) {
        if (createdBy == null) {
            node.putNull("createdBy");
        } else {
            node.put("createdBy", createdBy);
        }
    }

    private static ArrayNode movements(ObjectNode root) {
        JsonNode list = root.get(MOVEMENTS);
        if (list instanceof ArrayNode array) {
            return array;
        }
        return root.putArray(MOVEMENTS);
    }

    private static int indexOf(ArrayNode list, String movementId) {
        for (int i = 0; i < list.size(); i++) {
            JsonNode id = list.get(i).get("id");
            if (id != null && movementId.equals(id.asString())) {
                return i;
            }
        }
        throw new MovementNotFound();
    }

    private static ObjectNode parseObject(String json, String what) {
        try {
            if (MAPPER.readTree(json) instanceof ObjectNode node) {
                return node;
            }
        } catch (JacksonException e) {
            // cae al error de abajo
        }
        throw new FinanceExceptions.BadRequest("El campo " + what + " no es un objeto JSON válido.");
    }

    static class MovementNotFound extends RuntimeException {
    }
}
