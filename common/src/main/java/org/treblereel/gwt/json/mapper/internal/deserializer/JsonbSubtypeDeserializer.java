/*
 * Copyright © 2022 Treblereel
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.treblereel.gwt.json.mapper.internal.deserializer;

import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.json.bind.JsonbException;
import jakarta.json.bind.serializer.DeserializationContext;
import java.util.HashMap;
import java.util.Map;
import org.treblereel.gwt.json.mapper.internal.Pair;

/**
 * Reads a {@code @JsonbTypeInfo} type: the subtype is chosen by the alias in the type key. A pair
 * with a {@code null} alias stands for the base type itself, it is used if there is no type key.
 */
public class JsonbSubtypeDeserializer<T> extends JsonbDeserializer<T> {

  private Map<String, JsonbDeserializer> types = new HashMap<>();
  private final String typeFieldName;

  public JsonbSubtypeDeserializer(String typeFieldName, Pair<String, JsonbDeserializer>... pairs) {
    this.typeFieldName = typeFieldName;
    for (Pair<String, JsonbDeserializer> pair : pairs) {
      types.put(pair.k, pair.v);
    }
  }

  @Override
  public T deserialize(JsonValue value, DeserializationContext ctx) {
    JsonObject valueHolder =
        (value instanceof JsonObject) ? ((JsonObject) value) : value.asJsonObject();
    if (valueHolder.containsKey(typeFieldName)) {
      String alias = valueHolder.getString(typeFieldName);
      if (alias != null && types.containsKey(alias)) {
        return (T) types.get(alias).deserialize(value, ctx);
      }
      throw new JsonbException(
          "Unknown alias \"" + alias + "\" of the type key \"" + typeFieldName + "\"");
    }
    // no type key: the base type itself, as JSON-B does
    if (types.containsKey(null)) {
      return (T) types.get(null).deserialize(value, ctx);
    }
    throw new JsonbException(
        "The type key \""
            + typeFieldName
            + "\" is missing and the base type cannot be instantiated");
  }
}
