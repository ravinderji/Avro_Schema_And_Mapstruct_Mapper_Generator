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
 * - Externalizes nested named types (record/enum) into separate .avsc files.
 * - Replaces inline definitions with fully-qualified-name references in parent schema.
 * - Writes the root schema only once under its namespace path to avoid duplicates.
 * - Sanitizes filenames to avoid illegal characters.
 */
public class AvroSchemaGenerator {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final LinkedHashMap<String, JsonNode> externalized = new LinkedHashMap<>();

    public static void generate(Class<?> rootClazz, File outputDir) throws Exception {
        outputDir.mkdirs();
        externalized.clear();

        // Build raw Avro Schema using Jackson AvroMapper
        AvroMapper avroMapper = AvroMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();

        Schema rawSchema = avroMapper.schemaFor(rootClazz).getAvroSchema();

        // Convert raw schema to JSON tree
        JsonNode rawJson = JSON.readTree(rawSchema.toString(true));

        // Transform JSON tree and externalize nested named types
        JsonNode cleanedRoot = transformNode(rawJson, getNamespace(rawJson), true);

        // Write externalized types first
        for (Map.Entry<String, JsonNode> e : externalized.entrySet()) {
            String fqName = e.getKey();
            JsonNode node = e.getValue();
            writeSchemaFile(outputDir, fqName, node);
        }

        // Write root schema under its namespace path
        String rootFQName = getFQName(cleanedRoot, getNamespace(cleanedRoot));
        writeSchemaFile(outputDir, rootFQName, cleanedRoot);
    }

    private static void writeSchemaFile(File outputDir, String fqName, JsonNode node) throws Exception {
        // Split FQ name by '.' and sanitize each segment
        String path = Arrays.stream(fqName.split("\\."))
                .map(AvroSchemaGenerator::sanitizeFileName)
                .reduce((a, b) -> a + File.separator + b)
                .orElse(sanitizeFileName(fqName));

        File f = new File(outputDir, path + ".avsc");
        f.getParentFile().mkdirs();
        try (FileWriter fw = new FileWriter(f)) {
            fw.write(JSON.writerWithDefaultPrettyPrinter().writeValueAsString(node));
        }
        System.out.println("Wrote schema: " + f.getAbsolutePath());
    }

    private static String sanitizeFileName(String name) {
        // Replace any character not allowed in filenames with underscore
        return name.replaceAll("[^a-zA-Z0-9_]", "_");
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
                String namespace = obj.has("namespace") ? obj.get("namespace").asText() : parentNamespace;
                String fqName = (namespace != null && !namespace.isEmpty()) ? (namespace + "." + name) : name;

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

                    // Avoid duplicate writes
                    externalized.putIfAbsent(sanitizeFQName(fqName), processedNamed);

                    // Replace inline definition with fully-qualified-name reference
                    return JSON.getNodeFactory().textNode(sanitizeFQName(fqName));
                }
                // Root node: fall through to transform children in-place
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

        // Array (for unions, array items)
        if (node.isArray()) {
            ArrayNode arr = JSON.createArrayNode();
            for (JsonNode e : node) {
                arr.add(transformNode(e, parentNamespace, false));
            }
            return arr;
        }

        // Primitives: return as-is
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

    private static String sanitizeFQName(String fqName) {
        return Arrays.stream(fqName.split("\\."))
                .map(AvroSchemaGenerator::sanitizeFileName)
                .reduce((a, b) -> a + "." + b)
                .orElse(sanitizeFileName(fqName));
    }

}