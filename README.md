# Avro MapStruct Generator

A powerful Java utility for generating Avro schemas and MapStruct mappers from Java DTO classes with minimal configuration.

[![Java Version](https://img.shields.io/badge/Java-17%2B-orange)](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
[![Maven Central](https://img.shields.io/maven-central/v/com.example/avro-mapstruct-generator)](https://mvnrepository.com/artifact/com.example/avro-mapstruct-generator)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

## Features

- **Automatic Schema Generation**: Convert Java DTOs to Avro schemas with a single command
- **Bidirectional Mapping**: Generate MapStruct mappers for both DTO-to-Avro and Avro-to-DTO conversions
- **Type Support**: Handles complex types including:
  - Nested objects and records
  - Enums with custom values
  - Collections (List, Set, Map)
  - Java 8 Date/Time types (LocalDateTime, LocalDate)
  - Custom type conversions
- **Flexible Output**: Choose between inline or standalone schema generation
- **Smart Scanning**: Automatic discovery of DTO classes with filtering options
- **Build Tool Integration**: Seamless integration with Maven and Gradle

## Prerequisites

- Java 17 or higher
- Maven 3.6.0+ or Gradle 7.0+
- Dependencies:
  - Avro 1.11.x
  - MapStruct 1.5.x
  - Jackson 2.15.x

## Quick Start

### Maven

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>avro-mapstruct-generator</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```groovy
implementation 'com.example:avro-mapstruct-generator:1.0.0'
```

### Command Line

```bash
# Clone the repository
git clone https://github.com/yourusername/avro-mapstruct-generator.git
cd avro-mapstruct-generator

# Build the project
mvn clean install

# Generate schemas and mappers
java -jar target/avro-mapstruct-generator.jar \
    --jar=path/to/your/dto-jar.jar \
    --out=generated \
    --packages=com.your.package
```

## Project Structure

```
src/
├── main/java/codtumlr/utility/
│   ├── App.java              # Main application entry point
│   ├── AvroSchemaGenerator.java # Avro schema generation logic
│   ├── MapperGenerator.java  # MapStruct mapper generation
│   ├── ClassScanner.java     # Classpath scanning utilities
│   ├── TypeUtils.java        # Type conversion helpers
│   ├── SchemaFlavor.java     # Schema generation strategies
│   └── EnumUtils.java        # Enum handling utilities
└── test/                    # Unit and integration tests
```

## Documentation

- [Usage Guide](USAGE.md) - Detailed usage instructions and examples
- [API Documentation](https://your-docs-url) - Javadoc API reference
- [Examples](/examples) - Sample DTOs and generated outputs

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.


## Acknowledgments

- [Apache Avro](https://avro.apache.org/)
- [MapStruct](https://mapstruct.org/)
- [Jackson](https://github.com/FasterXML/jackson)

---

<p align="center">
  Built with ❤️ by Ravinderjeet Singh Nagapl
</p>
