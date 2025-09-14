package codtumlr.utility;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.avro.AvroMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.avro.Schema;

import java.io.File;
import java.io.FileWriter;
import java.util.*;

/**
 * AvroSchemaGenerator
 *
 * Features:
 * - Externalizes nested named types (record/enum) into separate .avsc files.
 * - Replaces inline definitions with fully-qualified-name references in parent schema.
 * - Automatically injects namespace if missing.
 * - Writes root schema only once under its namespace path.
 * - Sanitizes directory paths (replaces '$' with '_').
 */
public class AvroSchemaGenerator {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final LinkedHashMap<String, JsonNode> externalized = new LinkedHashMap<>();

    public static void generate(Class<?> rootClazz, File outputDir) throws Exception {
        outputDir.mkdirs();
        externalized.clear();

        // 1) Build raw Avro Schema using Jackson AvroMapper
        AvroMapper avroMapper = AvroMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();

        Schema rawSchema = avroMapper.schemaFor(rootClazz).getAvroSchema();

        // 2) Convert raw schema to JSON tree for safe editing
        JsonNode rawJson = JSON.readTree(rawSchema.toString(true));

        // 3) Transform JSON tree and externalize nested named types
        JsonNode cleanedRoot = transformNode(rawJson, getNamespace(rawJson), true);

        // 4) Write externalized types first
        for (Map.Entry<String, JsonNode> e : externalized.entrySet()) {
            String fqName = e.getKey();
            JsonNode node = e.getValue();
            File f = new File(outputDir, sanitizePath(fqName) + ".avsc");
            f.getParentFile().mkdirs();
            try (FileWriter fw = new FileWriter(f)) {
                fw.write(JSON.writerWithDefaultPrettyPrinter().writeValueAsString(node));
            }
            System.out.println("Wrote external schema: " + f.getAbsolutePath());
        }

        // 5) Write root schema under its namespace path
        String rootFQName = getFQName(cleanedRoot, getNamespace(cleanedRoot));
        File rootFile = new File(outputDir, sanitizePath(rootFQName) + ".avsc");
        rootFile.getParentFile().mkdirs();
        try (FileWriter fw = new FileWriter(rootFile)) {
            fw.write(JSON.writerWithDefaultPrettyPrinter().writeValueAsString(cleanedRoot));
        }
        System.out.println("Wrote root schema: " + rootFile.getAbsolutePath());
    }

    private static JsonNode transformNode(JsonNode node, String parentNamespace, boolean isRoot) {
        if (node == null || node.isNull()) return node;

        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;

            JsonNode typeNode = obj.get("type");
            String typeStr = (typeNode != null && typeNode.isTextual()) ? typeNode.asText() : null;
            boolean isNamedType = typeStr != null && (typeStr.equals("record") || typeStr.equals("enum")) && obj.has("name");

            if (isNamedType) {
                String name = obj.get("name").asText();
                // Inject namespace if missing
                String namespace = obj.has("namespace") ? obj.get("namespace").asText() : parentNamespace;
                ((ObjectNode) obj).put("namespace", namespace != null ? namespace : "default");

                String fqName = namespace != null && !namespace.isEmpty() ? namespace + "." + name : name;

                if (!isRoot) {
                    // Transform children first
                    ObjectNode processedNamed = JSON.createObjectNode();
                    Iterator<Map.Entry<String, JsonNode>> fields = obj.fields();
                    while (fields.hasNext()) {
                        Map.Entry<String, JsonNode> ent = fields.next();
                        String key = ent.getKey();
                        JsonNode val = ent.getValue();
                        if ("fields".equals(key) && val.isArray()) {
                            ArrayNode fieldsArr = JSON.createArrayNode();
                            for (JsonNode f : val) {
                                ObjectNode fNode = JSON.createObjectNode();
                                if (f.has("name")) fNode.set("name", f.get("name"));
                                if (f.has("doc")) fNode.set("doc", f.get("doc"));
                                fNode.set("type", transformNode(f.get("type"), namespace, false));
                                if (f.has("default")) fNode.set("default", f.get("default"));
                                if (f.has("order")) fNode.set("order", f.get("order"));
                                if (f.has("aliases")) fNode.set("aliases", f.get("aliases"));
                                fieldsArr.add(fNode);
                            }
                            processedNamed.set("fields", fieldsArr);
                        } else if ("symbols".equals(key) && val.isArray()) {
                            processedNamed.set("symbols", val.deepCopy());
                        } else if ("type".equals(key) || "name".equals(key) || "namespace".equals(key) || "doc".equals(key) || "aliases".equals(key)) {
                            processedNamed.set(key, val);
                        } else {
                            processedNamed.set(key, transformNode(val, namespace, false));
                        }
                    }

                    if (!externalized.containsKey(fqName)) {
                        externalized.put(fqName, processedNamed);
                    }

                    // Replace inline definition with FQ name reference
                    return JSON.getNodeFactory().textNode(fqName);
                }
                // Root: fall through
            }

            // Transform object properties recursively
            ObjectNode out = JSON.createObjectNode();
            String myNs = node.has("namespace") ? node.get("namespace").asText() : parentNamespace;
            Iterator<Map.Entry<String, JsonNode>> it = obj.fields();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> ent = it.next();
                String key = ent.getKey();
                JsonNode child = ent.getValue();
                if ("type".equals(key)) {
                    out.set("type", transformNode(child, myNs, false));
                } else if ("fields".equals(key) && child.isArray()) {
                    ArrayNode fieldsArr = JSON.createArrayNode();
                    for (JsonNode f : child) {
                        ObjectNode fNode = JSON.createObjectNode();
                        if (f.has("name")) fNode.set("name", f.get("name"));
                        if (f.has("doc")) fNode.set("doc", f.get("doc"));
                        fNode.set("type", transformNode(f.get("type"), myNs, false));
                        if (f.has("default")) fNode.set("default", f.get("default"));
                        if (f.has("order")) fNode.set("order", f.get("order"));
                        if (f.has("aliases")) fNode.set("aliases", f.get("aliases"));
                        fieldsArr.add(fNode);
                    }
                    out.set("fields", fieldsArr);
                } else {
                    out.set(key, transformNode(child, myNs, false));
                }
            }
            return out;
        }

        // Array / union
        if (node.isArray()) {
            ArrayNode arr = JSON.createArrayNode();
            for (JsonNode e : node) {
                arr.add(transformNode(e, parentNamespace, false));
            }
            return arr;
        }

        // Primitive: return as-is
        return node;
    }

    private static String getNamespace(JsonNode node) {
        return (node != null && node.has("namespace") && node.get("namespace").isTextual())
                ? node.get("namespace").asText() : null;
    }

    private static String getFQName(JsonNode node, String defaultNamespace) {
        if (node.has("name")) {
            String name = node.get("name").asText();
            String ns = node.has("namespace") ? node.get("namespace").asText() : defaultNamespace;
            return (ns != null && !ns.isEmpty()) ? ns + "." + name : name;
        }
        return "UnknownRoot";
    }

    private static String sanitizePath(String fqName) {
        return fqName.replaceAll("\\$", "_").replace('.', File.separatorChar);
    }
}