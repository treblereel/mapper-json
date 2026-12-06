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

package org.treblereel.gwt.json.mapper.internal.deserializer.map;

import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.json.bind.serializer.DeserializationContext;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import org.treblereel.gwt.json.mapper.internal.deserializer.JsonbDeserializer;

/**
 * Reads a JSON object into a {@link Map}: the property names become the keys.
 *
 * @param <M> map type, created by {@code mapFactory}
 * @param <K> key type, created from a property name by {@code keyDeserializer}
 * @param <V> value type
 */
public class MapJsonDeserializer<M extends Map<K, V>, K, V> extends JsonbDeserializer<M> {

  private final Function<String, K> keyDeserializer;
  private final JsonbDeserializer<V> valueDeserializer;
  private final Supplier<M> mapFactory;

  public MapJsonDeserializer(
      Function<String, K> keyDeserializer,
      JsonbDeserializer<V> valueDeserializer,
      Supplier<M> mapFactory) {
    this.keyDeserializer = keyDeserializer;
    this.valueDeserializer = valueDeserializer;
    this.mapFactory = mapFactory;
  }

  @Override
  public M deserialize(JsonValue json, DeserializationContext ctx) {
    if (json == null) {
      return null;
    }
    JsonObject object = json instanceof JsonObject ? (JsonObject) json : json.asJsonObject();
    M map = mapFactory.get();
    for (String name : object.keySet()) {
      K key = keyDeserializer.apply(name);
      if (object.isNull(name)) {
        map.put(key, null);
      } else {
        map.put(key, valueDeserializer.deserialize(object.get(name), ctx));
      }
    }
    return map;
  }
}
