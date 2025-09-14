# Avro MapStruct Generator - Complete Usage Guide

## Table of Contents
- [Basic Usage](#basic-usage)
- [Command Line Interface](#command-line-interface)
- [Programmatic API](#programmatic-api)
- [Schema Generation Modes](#schema-generation-modes)
- [Type Mapping Reference](#type-mapping-reference)
- [Examples](#examples)
- [Best Practices](#best-practices)
- [Troubleshooting](#troubleshooting)

## Basic Usage

The Avro MapStruct Generator provides multiple ways to generate Avro schemas and MapStruct mappers from your Java DTOs.

### Command Line Interface (CLI)

```bash
java -jar avro-mapstruct-generator.jar \
    --jar=<path-to-jar> \
    --out=<output-directory> \
    [--packages=<package-list>] \
    [--classes=<class-list>] \
```

### Maven Plugin

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <annotationProcessorPaths>
            <path>
                <groupId>com.example</groupId>
                <artifactId>avro-mapstruct-generator</artifactId>
                <version>1.0.0</version>
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
```

## Command Line Interface

### Options

| Option | Required | Description | Default |
|--------|----------|-------------|---------|
| `--jar` | Yes | Path to JAR file containing DTO classes | - |
| `--out` | No | Output directory for generated files | `./generated` |
| `--packages` | No | Comma-separated list of package names to scan | All packages |
| `--classes` | No | Comma-separated list of fully qualified class names | All classes |

## Programmatic API

You can also use the generator programmatically:

```java
// Generate schemas and mappers for specific classes
AvroSchemaGenerator.generate(
    MyDtoClass.class,
    new File("output/schemas")
);

// Generate mappers for DTOs
MapperGenerator.generate(
    MyDtoClass.class,
    new File("output/mappers"),
    getClass().getClassLoader()
);
```

## Schema Generation Modes

### 1. INLINE Mode
Generates a single `.avsc` file with all type definitions inlined.

**Example Output:**
```json
{
  "type": "record",
  "name": "Order",
  "fields": [
    {
      "name": "orderId",
      "type": "string"
    },
    {
      "name": "items",
      "type": {
        "type": "array",
        "items": {
          "type": "record",
          "name": "OrderItem",
          "fields": [
            {"name": "productId", "type": "string"},
            {"name": "quantity", "type": "int"}
          ]
        }
      }
    }
  ]
}
```

### 2. STANDALONE Mode (Default)
Generates separate `.avsc` files for each type with proper references.

**File: Order.avsc**
```json
{
  "type": "record",
  "name": "Order",
  "namespace": "com.example.dto",
  "fields": [
    {"name": "orderId", "type": "string"},
    {"name": "items", "type": {"type": "array", "items": "com.example.dto.OrderItem"}}
  ]
}
```

**File: OrderItem.avsc**
```json
{
  "type": "record",
  "name": "OrderItem",
  "namespace": "com.example.dto",
  "fields": [
    {"name": "productId", "type": "string"},
    {"name": "quantity", "type": "int"}
  ]
}
```

## Type Mapping Reference

| Java Type | Avro Type | Notes |
|-----------|-----------|-------|
| String | string | UTF-8 encoded string |
| int/Integer | int | 32-bit signed integer |
| long/Long | long | 64-bit signed integer |
| float/Float | float | 32-bit IEEE 754 floating point |
| double/Double | double | 64-bit IEEE 754 floating point |
| boolean/Boolean | boolean | Binary value |
| byte[] | bytes | Sequence of 8-bit unsigned bytes |
| java.time.Instant | long | Milliseconds since epoch |
| java.time.LocalDate | int | Days since epoch |
| Enum | enum | Mapped to Avro enum |
| Collection<T> | array | Mapped to Avro array |
| Map<K,V> | map | Mapped to Avro map |
| Custom Class | record | Mapped to Avro record |

## Examples

### Basic Example

```bash
# Generate schemas and mappers for all DTOs in the JAR
java -jar avro-mapstruct-generator.jar \
    --jar=my-dtos.jar \
    --out=generated
```

### Advanced Example

```bash
# Generate only for specific packages with custom schema flavor
java -jar avro-mapstruct-generator.jar \
    --jar=my-dtos.jar \
    --out=generated \
    --packages=com.example.orders,com.example.customers \
    --include-dependencies
```

## Best Practices

1. **Package Organization**
   - Keep DTOs in dedicated packages (e.g., `com.example.dto`)
   - Use consistent naming conventions (e.g., suffix DTOs with `Dto`)

2. **Schema Evolution**
   - Always include default values for new fields
   - Use wrapper types (e.g., `Integer` instead of `int`) for optional fields
   - Document schema changes in your API documentation

3. **Performance**
   - Reuse generated mappers when possible
   - Consider using the `@Mapper(componentModel = "spring")` for Spring integration
   - Cache generated schemas in production

## Troubleshooting

### Common Issues

1. **Class Not Found**
   - Ensure all dependencies are included in the classpath
   - Use `--include-dependencies` if scanning a fat JAR

2. **Schema Generation Failures**
   - Check for circular dependencies in your DTOs
   - Ensure all custom types have proper getters/setters
   - Verify that all types are serializable

3. **Mapper Generation Issues**
   - Ensure MapStruct annotations are properly processed
   - Check for naming conflicts between DTO and Avro fields
   - Verify that all required type converters are registered

### Getting Help

For additional support, please [open an issue](https://github.com/yourusername/avro-mapstruct-generator/issues) with:
- The command you ran
- Relevant code snippets
- Stack traces (if any)
- Expected vs. actual behavior

---
 2025 Ravinderjeet Singh Nagapl. All rights reserved.
