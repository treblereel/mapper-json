[![GitHub license](https://img.shields.io/github/license/treblereel/mapper-json)](https://github.com/treblereel/mapper-json/blob/main/LICENSE)
[![Maven Central](https://img.shields.io/maven-central/v/org.treblereel.gwt.json.mapper/processor)](https://central.sonatype.com/artifact/org.treblereel.gwt.json.mapper/processor)
![Gitter](https://img.shields.io/gitter/room/vertispan/j2cl)
[![Java CI with Maven](https://github.com/treblereel/mapper-xml/actions/workflows/maven.yml/badge.svg)](https://github.com/treblereel/mapper-json/actions/workflows/maven.yml)

# mapper-json
mapper-json is an annotation-processor-based JSON-B (JSON Binding) like mapper that works both on the client side - GWT and J2CL - and on the JVM side with "Code-first" approach.

## Get started

1. Add relevant dependencies to your pom.xml

```xml
    <dependency>
        <groupId>org.treblereel.gwt.json.mapper</groupId>
        <artifactId>common</artifactId>
        <version>${project.version}</version>
    </dependency>

    <dependency>
        <groupId>org.treblereel.gwt.json.mapper</groupId>
        <artifactId>processor</artifactId>
        <version>${project.version}</version>
        <scope>provided</scope>
    </dependency>

```
2. In case you use GWT2, add the `inherits` directive to your `gwt.xml` file:

```xml
<inherits name='org.treblereel.gwt.json.Mapper' />
```

3. Annotate POJOs with the @JSONMapper annotation:

```xml
import org.treblereel.gwt.json.mapper.annotation.JSONMapper;
    
@JSONMapper
public class Person {
    
   private String firstName;
   private String lastName;
       
   public String getFirstName() {
      return firstName;
   }
       
   public void setFirstName(String firstName) {
      this.firstName = firstName;
   }
       
   public String getLastName() {
      return lastName;
   }
       
   public void setLastName(String lastName) {
       this.lastName = lastName;
   }
}
```

Setup is complete.

## Using JSON mapper

The annotation processor will generate the JSON mapper for the `Person` class.

Example of serializing `Person` to `JSON`:

```java
Person_JsonMapperImpl mapper = new Person_JsonMapperImpl();

Person person = new Person();
person.setFirstName("John");
person.setLastName("Doe");

String json = mapper.toJSON(person);
// {"firstName":"John","lastName":"Doe"}
```

Example of deserializing to POJO:

```java
Person_JsonMapperImpl mapper = new Person_JsonMapperImpl();

Person person = mapper.fromJSON("{\"firstName\":\"John\",\"lastName\":\"Doe\"}")
```

## Supported annotations and data types:

Supported `JSON-B` annotations:

* [@JsonbProperty](###@JsonbProperty)
* [@JsonbTypeSerializer](###@JsonbTypeSerializer)
* [@JsonbTypeDeserializer](###@JsonbTypeDeserializer)
* [@JsonbTransient](###@JsonbTransient)
* [@JsonbPropertyOrder](###@JsonbPropertyOrder)
* [@JsonbCreator](###@JsonbCreator)
* [@JsonbNillable](###@JsonbNillable)
* [@JsonbTypeInfo](###@JsonbTypeInfo)

Supported data types:

* primitives and their wrappers, `String`, `BigDecimal`, `BigInteger`, enums
* beans, including inherited properties
* arrays of all of the above
* `List`, `ArrayList`, `LinkedList`, `Set`, `HashSet`, `LinkedHashSet`, `SortedSet`, `TreeSet`
* records: the components are the properties, the canonical constructor creates the instance
* `Map` with `String`, boxed primitive, `BigDecimal`, `BigInteger` or enum keys; it is written as a JSON object

See [Differences from JSON-B](#differences-from-json-b) for what is not supported.

### @JsonbProperty
Allows customization of field (or JavaBean property) name.This name is used either in serialization or in deserialization.
* field

```java
public class Person {
    @JsonbProperty("_firstName")
    private String firstName;

    @JsonbProperty("_lastName")
    private String lastName;
}

//{"_firstName":"John","_lastName":"Doe"}
```

### @JsonbTypeSerializer
### @JsonbTypeDeserializer
Annotation provides way how to set custom JsonbSerializer/JsonbDeserializer to field or JavaBean property.
* field
* type

```java
  @JsonbTypeSerializer(ObjectJsonbTypeSerializer.class)
  @JsonbTypeDeserializer(ObjectJsonbTypeDeserializer.class)
  private Object holder;
```

JsonbSerializer:
```java
public class ObjectJsonbTypeSerializer implements JsonbSerializer<Object> {

    Translation_JsonSerializerImpl translation_JsonSerializerImpl =
            new Translation_JsonSerializerImpl();

    @Override
    public void serialize(Object obj, JsonGenerator generator, SerializationContext ctx) {
        if (obj instanceof Boolean) {
            generator.write("holder", ((Boolean) obj));
        } else if (obj instanceof Translation) {
            translation_JsonSerializerImpl.serialize((Translation) obj, "holder", generator, ctx);
        }
    }
}
```

JsonbDeserializer:
```java
public class ObjectJsonbTypeDeserializer extends JsonbDeserializer<Object> {

    Translation_JsonDeserializerImpl translation_JsonDeserializerImpl =
            new Translation_JsonDeserializerImpl();

    @Override
    public Object deserialize(JsonValue value, DeserializationContext ctx) {

        if (value.getValueType() != JsonValue.ValueType.NULL) {
            if (value.getValueType() == JsonValue.ValueType.TRUE
                    || value.getValueType() == JsonValue.ValueType.FALSE) {
                if (value.getValueType() == JsonValue.ValueType.TRUE) {
                    return true;
                } else {
                    return false;
                }
            } else if (value.getValueType() == JsonValue.ValueType.OBJECT) {
                return translation_JsonDeserializerImpl.deserialize(value, ctx);
            }
        }
        return null;
    }
}
```

### @JsonbTransient
Prevents mapping of a Java Bean property, field or type to JSON representation.

* field
```java
@JSONMapper
public class Person {

    @JsonbTransient
    private String firstName;

    private String lastName;
}
//{"lastName":"Doe"}
```

### @JsonbPropertyOrder
JsonbPropertyOrder allows us to specify the order of properties in the JSON representation of the class, which can be useful when working with systems that have strict ordering requirements.

* type
```java
@JSONMapper
@JsonbPropertyOrder({"property3", "property2", "property1"})
public class MyClass {
    private String property1;
    private String property2;
    private String property3;
    // getters and setters
}
//{"property3":"value3","property2":"value2","property1":"value1"}
```

Without `@JsonbPropertyOrder` the properties are written in the JSON-B default order: the properties of a superclass go first, within a class they are sorted lexicographically by the JSON name.

### @JsonbCreator
Marks a constructor or a static factory method that creates the bean, so the bean may have `final` fields and no setters. The parameters are matched by `@JsonbProperty` or by the parameter name. A parameter that is missing in the JSON gets `null` or the default value of the primitive.

* constructor
* static factory method

```java
@JSONMapper
public class Person {

    private final String name;
    private final int age;

    @JsonbCreator
    public Person(@JsonbProperty("name") String name, @JsonbProperty("age") int age) {
        this.name = name;
        this.age = age;
    }
    // getters
}
```

### Records
A record is mapped like any other bean. The annotations go on the components. A component that is missing in the JSON gets `null` or the default value of the primitive.

```java
@JSONMapper
public record Person(@JsonbProperty("first_name") String firstName, int age) {}

//{"age":30,"first_name":"John"}
```

### @JsonbNillable
By default a `null` property is not written. `@JsonbNillable` writes it as JSON `null`. The annotation on a field overrides the one on the class, which overrides the one on the package.

* field
* type
* package

```java
@JSONMapper
@JsonbNillable
public class Person {
    private String firstName;

    @JsonbNillable(false)
    private String lastName;
}
//{"firstName":null}
```

### @JsonbTypeInfo
Polymorphic types: the alias of the subtype is written as the type key, `@type` by default, and the subtype is chosen by it when the JSON is read.

* type

```java
@JsonbTypeInfo(
    key = "kind",
    value = {@JsonbSubtype(alias = "car", type = Car.class)})
public class Vehicle {
    private String name;
}

public class Car extends Vehicle {
    private int doors;
}

@JSONMapper
public class Garage {
    private List<Vehicle> vehicles;
}
//{"vehicles":[{"kind":"car","name":"c","doors":4},{"name":"v"}]}
```

A concrete base type is written without the type key, and a JSON object without the type key is read as the base type. If the base type is an interface or an abstract class, a missing type key is an error. An unknown alias is an error as well.

The subtypes are resolved at compile time: a subtype that is not listed as a `@JsonbSubtype` cannot be written, it is a `JsonbException`.

## Differences from JSON-B

mapper-json generates the mappers at compile time and uses no reflection, so it implements a subset of JSON-B. The JSON it writes for the supported types is the same as the one of a JSON-B implementation with the default configuration, and it reads the JSON written by such an implementation.

How the properties are found:

* A property is a field that has a getter and, unless the bean has a `@JsonbCreator`, a setter. A field without them is a compilation error. A getter without a field is not a property, a public field is not accessed directly.
* The annotations are read from the fields and from the parameters of a `@JsonbCreator`, the ones on getters and setters are ignored.
* `@JsonbTypeSerializer` and `@JsonbTypeDeserializer` must be used together.
* `final` fields are (de)serialized only if the bean has a `@JsonbCreator`.

Not supported:

* the `Jsonb`, `JsonbBuilder` and `JsonbConfig` API, and therefore the runtime configuration: naming strategies, `withNullValues`, formatting, I-JSON, the binary data strategy
* `@JsonbDateFormat`, `@JsonbNumberFormat`, `@JsonbTypeAdapter`, `@JsonbVisibility`, `@JsonbProperty(nillable = true)`
* `Optional`, `java.time` and `java.util.Date`/`Calendar`, `UUID`, `URI`/`URL`, `Queue`/`Deque`, the `JsonValue` types; a property of type `Object` needs a custom serializer
* a collection, an array or a primitive as the root value: only beans have mappers
* subtypes of a `@JsonbTypeInfo` type that are not listed as `@JsonbSubtype`

Characters are written as JSON strings. Earlier versions wrote them as numbers, such documents are still read.
