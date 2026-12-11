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

package org.treblereel.gwt.json.mapper.internal.serializer.map;

import jakarta.json.bind.serializer.JsonbSerializer;
import jakarta.json.bind.serializer.SerializationContext;
import jakarta.json.stream.JsonGenerator;
import java.util.Map;
import java.util.function.Function;
import org.treblereel.gwt.json.mapper.internal.serializer.JsonSerializer;

/**
 * Writes a {@link Map} as a JSON object: the keys become property names, as JSON-B does. A null
 * value is written as JSON {@code null}.
 *
 * @param <K> key type, converted to a property name by {@code keySerializer}
 * @param <V> value type
 */
public class MapJsonSerializer<K, V> extends JsonSerializer<Map<K, V>> {

  private final Function<K, String> keySerializer;
  private final JsonbSerializer<V> valueSerializer;

  public MapJsonSerializer(Function<K, String> keySerializer, JsonbSerializer<V> valueSerializer) {
    this.keySerializer = keySerializer;
    this.valueSerializer = valueSerializer;
  }

  @Override
  public void serialize(
      Map<K, V> map, String property, JsonGenerator generator, SerializationContext ctx) {
    if (map != null) {
      JsonGenerator object = generator.writeStartObject(property);
      writeEntries(map, object, ctx);
      object.writeEnd();
    }
  }

  @Override
  public void serialize(Map<K, V> map, JsonGenerator generator, SerializationContext ctx) {
    if (map != null) {
      writeEntries(map, generator, ctx);
    }
  }

  private void writeEntries(Map<K, V> map, JsonGenerator object, SerializationContext ctx) {
    for (Map.Entry<K, V> entry : map.entrySet()) {
      String key = entry.getKey() == null ? "null" : keySerializer.apply(entry.getKey());
      V value = entry.getValue();
      if (value == null) {
        object.writeNull(key);
      } else if (valueSerializer instanceof JsonSerializer) {
        ((JsonSerializer<V>) valueSerializer).serialize(value, key, object, ctx);
      } else {
        // a user provided @JsonbTypeSerializer writes the value of the key
        valueSerializer.serialize(value, object.writeKey(key), ctx);
      }
    }
  }
}
