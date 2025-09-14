# Avro MapStruct Generator - Complete Usage Guide

## Table of Contents
- [Basic Usage](#basic-usage)
- [Command Line Interface](#command-line-interface)
- [Programmatic API](#programmatic-api)
- [Type Mapping Reference](#type-mapping-reference)
- [Examples](#examples)
- [Best Practices](#best-practices)
- [Troubleshooting](#troubleshooting)
- [Sample Nested DTOs](#sample-nested-dtos)

## Basic Usage

The Avro MapStruct Generator provides multiple ways to generate Avro schemas and MapStruct mappers from your Java DTOs.

### Command Line Interface (CLI)

```bash
java -jar avro-mapstruct-generator.jar \
    --jar=<path-to-jar> \
    --out=<output-directory> \
    [--packages=<package-list>] \
    [--classes=<class-list>]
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
# Generate only for specific packages
java -jar avro-mapstruct-generator.jar \
    --jar=my-dtos.jar \
    --out=generated \
    --packages=com.example.orders,com.example.customers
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

## Sample Nested DTOs

The project includes a set of sample DTOs in the `sample_nested_dto` module that demonstrate complex object relationships and type mappings. These samples are perfect for testing the generator's capabilities.

### Sample DTO Structure

The sample includes the following DTOs with complex relationships:

1. **User** - Represents an e-commerce user with orders and addresses
2. **Order** - Contains order details with line items and status history
3. **OrderItem** - Individual items within an order
4. **PaymentInfo** - Payment details with transaction history
5. **Shipment** - Shipping information with tracking events
6. **Address** - Physical address information

### Example: Generating Schemas from Sample DTOs

1. First, build the sample module:

```bash
cd sample_nested_dto
mvn clean install
```

2. Then generate schemas and mappers:

```bash
# Generate for all DTOs in the sample
java -jar ../target/avro-mapstruct-generator.jar \
    --jar=target/sample-nested-dto-1.0.0.jar \
    --out=generated \
    --packages=poc.ecomm.dto

# Or generate for specific DTOs
java -jar ../target/avro-mapstruct-generator.jar \
    --jar=target/sample-nested-dto-1.0.0.jar \
    --out=generated \
    --classes=poc.ecomm.dto.User,poc.ecomm.dto.Order
```

### Key Features Demonstrated

1. **Complex Nested Objects**:
   ```java
   public class Order {
       private String id;
       private List<OrderItem> items;
       private List<OrderStatusHistory> statusHistory;
       // ...
   }
   ```

2. **Polymorphic Types**:
   ```java
   public abstract class PaymentMethod {
       // Base class with common fields
   }
   
   public static class CreditCard extends PaymentMethod { /* ... */ }
   public static class BankAccount extends PaymentMethod { /* ... */ }
   public static class DigitalWallet extends PaymentMethod { /* ... */ }
   ```

3. **Temporal Types**:
   ```java
   public class OrderStatusHistory {
       private LocalDateTime timestamp;
       // ...
   }
   ```

4. **Collections and Maps**:
   ```java
   public class User {
       private Map<String, Address> addresses;  // Keyed by address type (e.g., "HOME", "WORK")
       private List<Order> orders;
       // ...
   }
   ```

### Expected Output

When you run the generator, it will create:

1. **Avro Schemas** (`*.avsc` files) for each DTO
2. **MapStruct Mappers** for converting between DTOs and Avro records


### Testing the Generated Code

You can test the generated mappers :

This will verify that:
- All DTOs can be converted to Avro records and back
- Nested objects and collections are properly handled
- Type conversions work as expected
- Polymorphic types are correctly serialized/deserialized

### Customizing the Sample

To experiment with different DTO structures:
1. Add new DTOs to the `poc.ecomm.dto` package
2. Update the existing DTOs with new fields or relationships
3. Run the generator to see how the schemas and mappers are updated

---
 2025 Ravinderjeet Singh Nagapl. All rights reserved.
