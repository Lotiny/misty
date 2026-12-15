package me.lotiny.misty.storage.impl.sql;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import me.lotiny.misty.storage.StorageRegistry;
import me.lotiny.misty.storage.StorageSerializer;
import me.lotiny.misty.storage.impl.AbstractSqlStorage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class H2Storage<T> extends AbstractSqlStorage<T> {

    public H2Storage(
            StorageRegistry storageRegistry, String uniqueKey, String tableName, StorageSerializer<T> serializer) {
        super(storageRegistry, uniqueKey, tableName, serializer);
    }

    @Override
    protected String getCreateTableSql() {
        return "CREATE TABLE IF NOT EXISTS " + tableName + " ("
                + uniqueKey + " VARCHAR(255) PRIMARY KEY, "
                + dataColumn + " CLOB"
                + ");";
    }

    @Override
    public Optional<T> find(String key, String value) {
        if (key.equals(uniqueKey)) {
            return super.find(key, value);
        }

        return readAll().stream()
                .filter(json -> {
                    JsonElement element = getPath(json, key);
                    return element != null
                            && element.isJsonPrimitive()
                            && element.getAsString().equals(value);
                })
                .findFirst()
                .map(serializer::fromJson);
    }

    @Override
    public Map<Integer, T> getTops(int count, String key) {
        Map<Integer, T> tops = new HashMap<>();
        int[] place = {1};

        readAll().stream()
                .filter(json -> getPath(json, "stats." + key) != null)
                .sorted(Comparator.comparingLong((JsonObject json) ->
                                getPath(json, "stats." + key).getAsLong())
                        .reversed())
                .limit(count)
                .forEach(json -> tops.put(place[0]++, serializer.fromJson(json)));
        return tops;
    }

    private List<JsonObject> readAll() {
        List<JsonObject> rows = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT " + dataColumn + " FROM " + tableName)) {
            while (rs.next()) {
                String jsonString = rs.getString(dataColumn);
                if (jsonString != null) {
                    rows.add(StorageRegistry.GSON.fromJson(jsonString, JsonObject.class));
                }
            }
        } catch (SQLException e) {
            log.error("{}", e.getMessage());
        }
        return rows;
    }

    private static JsonElement getPath(JsonObject json, String path) {
        JsonElement current = json;
        for (String part : path.split("\\.")) {
            if (current == null || !current.isJsonObject()) {
                return null;
            }
            current = current.getAsJsonObject().get(part);
        }
        return current == null || current.isJsonNull() ? null : current;
    }

    @Override
    protected String getFindJsonSql(String key) {
        throw new UnsupportedOperationException("H2 lookups are done in Java");
    }

    @Override
    protected String getTopsSql(String key) {
        throw new UnsupportedOperationException("H2 lookups are done in Java");
    }

    @Override
    protected String getUpsertSql() {
        return "MERGE INTO " + tableName + " (" + uniqueKey + ", " + dataColumn + ")" + " KEY(" + uniqueKey
                + ") VALUES (?, ?)";
    }

    @Override
    protected void bindJsonParam(PreparedStatement pstmt, int index, String json) throws SQLException {
        pstmt.setString(index, json);
    }
}
