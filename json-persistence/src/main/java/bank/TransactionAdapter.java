package bank;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;

public class TransactionAdapter
        implements JsonSerializer<Transaction>,
                   JsonDeserializer<Transaction> {

    @Override
    public JsonElement serialize(
            Transaction transaction,
            Type type,
            JsonSerializationContext context) {

        if (!(transaction instanceof Payment)
                && !(transaction instanceof IncomingTransfer)
                && !(transaction instanceof OutgoingTransfer)) {
            throw new JsonParseException(
                    "Nicht unterstützter Transaktionstyp.");
        }
        JsonObject result = new JsonObject();
        result.addProperty("CLASSNAME",
                transaction.getClass().getSimpleName());

        result.add("INSTANCE", context.serialize(transaction, transaction.getClass()));
        return result;
    }

    @Override
    public Transaction deserialize(
            JsonElement json,
            Type type,
            JsonDeserializationContext context)
            throws JsonParseException {
        if (!json.isJsonObject()) {
            throw new JsonParseException(
                    "Eine Transaktion muss ein JSON-Objekt sein.");
        }

        JsonObject object = json.getAsJsonObject();
        if (!object.has("CLASSNAME") || !object.has("INSTANCE")) {
            throw new JsonParseException("CLASSNAME oder INSTANCE fehlt.");
        }

        String classname = object.get("CLASSNAME").getAsString();
        JsonElement instance = object.get("INSTANCE");

        switch (classname) {
            case "Payment":
                return context.deserialize(instance, Payment.class);
            case "IncomingTransfer":
                return context.deserialize(instance, IncomingTransfer.class);
            case "OutgoingTransfer":
                return context.deserialize(instance, OutgoingTransfer.class);
            default:
                throw new JsonParseException("Unbekannte Transaktionsklasse: " + classname);
        }
    }
}
