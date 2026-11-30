/*
 * AvaTax Software Development Kit for Java (JRE)
 *
 * (c) 2004-2025 Avalara, Inc.
 *
 * For the full copyright and license information, please view the LICENSE
 * file that was distributed with this source code.
 *
 * Avalara Cross-Border Trade API
 *
 * The Avalara Cross-Border Trade API lets you build trade compliance into your own systems.  Nine cross-border trade compliance capabilities — classification, landed cost, restrictions, denied-party screening, country-of-origin / price / weight estimates, description enhancement, and tariff search — all under `/api/v1/trade/`.  ## Endpoint shapes  Each capability is exposed once, as **`POST {resource}`** (for example `POST /api/v1/trade/hs-classifications`). Every call is stateless compute: no resource is created, addressed, or retrievable. Errors are always RFC 9457 `application/problem+json`.  ## Authentication  Every request must be authenticated, for an account that has the Cross-Border Trade API enabled. Two mechanisms are supported:  - **License Key**, recommended for server-to-server integrations. Send your Account ID and a   License Key: `Authorization: Basic <Base64Encoded(AccountID:LicenseKey)>`. See `licenseKey`. - Bearer Token Authentication with an Avalara Identity access token:   `Authorization: Bearer <token>`. See `bearerAuth`.  All requests must be sent over HTTPS. Credentials are environment-specific: sandbox credentials do not work against production. Missing or invalid credentials return `401`; valid credentials for an account without access return `403`.  ### License Key  - A License Key is a secret generated for your Avalara account. Together with the Account   ID it identifies the account, not a person, so calls keep working when users change or   reset their passwords. - The Account ID is the 10-digit number of your Avalara account. It is shown in the   Avalara portal and in the welcome email for the account. - An account can have several named License Keys. Use a separate key per integration so   each can be replaced on its own. - A key created in sandbox (`https://sandbox.admin.avalara.com`) works only against the   sandbox server. A key created in production (`https://admin.avalara.com`) works only   against the production server.  ### How to obtain a License Key  1. Sign in to the Avalara portal for the target environment with a user that has the    **Account Admin** role. Users without it can view the list of keys but cannot create one. 2. Go to **Settings > License and API keys** and generate a new key with a descriptive name    (30 characters or fewer, for example `Trade API - checkout`). 3. Copy the key immediately. It is shown only once and cannot be retrieved later; if it is    lost, create a new key. 4. If key generation is not offered for your account, contact your Avalara account manager.  A user with the Account Admin role can also manage keys through the AvaTax REST v2 API, authenticating with username and password:  - List keys (names and dates only, never values): `GET /api/v2/accounts/{accountId}/licensekeys` - Create a named key: `POST /api/v2/accounts/{accountId}/licensekey` with body   `{\"name\": \"<key name>\"}`. The value is returned once in the response. Creating a key does   not revoke existing keys. - Delete a named key: `DELETE /api/v2/accounts/{accountId}/licensekey/{licenseKeyName}`   (URL-encode the name). - Do not call `POST /api/v2/accounts/{accountId}/resetlicensekey` unless you mean to replace   the account's default key. It invalidates that key for every integration that uses it.  The AvaTax REST hosts are `https://sandbox-rest.avatax.com` (sandbox) and `https://rest.avatax.com` (production).  ### Using and verifying the key  - Example: Account ID `1234567890` and License Key `myLicenseKey` give   `Authorization: Basic MTIzNDU2Nzg5MDpteUxpY2Vuc2VLZXk=`. - Check a key before calling the Trade API with `GET /api/v2/utilities/ping` on the AvaTax   REST host using the same header. A valid key returns `\"authenticated\": true` and   `\"authenticationType\": \"AccountIdLicenseKey\"`. - A wrong, deleted or malformed key returns `401`. - Store the License Key in a secrets manager. Never embed it in client-side code (browser or   mobile apps), commit it to source control, or write it to logs. If a key is exposed,   create a new key, switch your integration to it, then delete the exposed key.  ## Versioning  Two independent version numbers appear in this document and they are not the same thing.  - **`/api/v1/`** in the path is the *contract* version. It changes only on a breaking change,   and a new major version is served alongside the old one. - **`info.version`** is the *document* revision. It advances whenever this specification is   edited — including additive, non-breaking changes — so it moves far more often than `v1`,   but starts aligned with it (`1.0.0`) rather than carrying an unrelated release number.  There is no per-request version header or query parameter. A caller integrates against `/api/v1/`. `info.version` is editorial metadata and should not be referenced by client code.  ## Standard HTTP headers  OpenAPI forbids declaring `Accept`, `Content-Type`, and `Authorization` as `parameters` (they are expressed through `content`, `responses`, and `securitySchemes` instead), so their handling is documented here rather than repeated per operation. All of the following apply uniformly to every operation.  | Header | Direction | Handling | |---|---|---| | `Authorization` | request | Required on every operation. `Basic <Base64Encoded(AccountID:LicenseKey)>` (see `licenseKey`) or `Bearer <token>` (see `bearerAuth`). | | `Content-Type` | request | Required on `POST`. `application/json` is the only accepted request media type; anything else is rejected with `415`. | | `Accept` | request | Success is always `application/json`; errors are always `application/problem+json` regardless of `Accept`. An unsatisfiable `Accept` is rejected with `406`. | | `Accept-Encoding` | request | `gzip` and `deflate` are honoured; responses are otherwise uncompressed. | | `Accept-Language` | request | Accepted and ignored. Response text — including `message` and `title` — is English only. Country, region, and currency codes are locale-independent. | | `Accept-Charset` | request | Accepted and ignored. Responses are always UTF-8. | | `Date` | request | Accepted and ignored. Requests are not timestamp-validated; credential expiry is the only time-bound check. | | `X-Correlation-ID` | both | Optional on request, always present on response. See the parameter description. | | `X-Avalara-Client` | request | Optional caller identification for diagnostics. | | `Retry-After` | response | Present on `429` and `503`. | | `Prefer` | — | Not applicable. There is no asynchronous, partial, or minimal-return mode to select; every call is synchronous and returns its full result. | | `If-Match`, `If-None-Match`, `If-Range` | — | Not applicable. Nothing is stored, so there is no entity to version; no `ETag` or `Last-Modified` is issued and conditional requests would have nothing to compare against. |  ## Stateless  Every endpoint is stateless. No request or result is persisted, nothing is retrievable afterwards, and there are no resource identifiers. A response is the complete and only record of a call.  Consequently **no `POST` returns a `Location` header**, and none ever will. A `Location` header presupposes a created resource with a URI that can be fetched later; there is no such URI here. This is a deliberate, documented departure from the usual expectation that `POST` returns `201` plus `Location` — these operations compute, they do not create, which is also why their operation ids are not `create…`.  Callers who need an audit trail — classification rationale for a customs entry, evidence of denied-party due diligence, the basis of a duty figure — must store the request and response themselves, together with the time of the call. Nothing can be reconstructed from this API after the fact.  ## Legal scope  Results are informational. They are not a customs ruling, a compliance determination, or legal advice. The importer of record remains responsible for the accuracy of every declaration.  `coo-predictions`, `price-predictions`, and `weight-predictions` return statistical outputs, each labelled with a `basis` field, and must not supply declared values on a customs entry. Customs value must be the transaction value actually paid — not a market estimate. Origin must be substantiated by supplier documentation — not a statistical prior. A predicted weight must be replaced by a measurement before filing. 
 *
 * @author     Sachin Baijal <sachin.baijal@avalara.com>
 * @author     Jonathan Wenger <jonathan.wenger@avalara.com>
 * @copyright  2004-2025 Avalara, Inc.
 * @license    https://www.apache.org/licenses/LICENSE-2.0
 * @link       https://github.com/avadev/Avalara-SDK-Java
 */

package Avalara.SDK.model.CrossBorder.V1;

import java.util.Objects;
import Avalara.SDK.model.CrossBorder.V1.TariffSearchRate;
import com.google.gson.TypeAdapter;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import Avalara.SDK.JSON;

/**
 * TariffSearchPunitiveRelief
 */
@javax.annotation.Generated(value = "org.openapitools.codegen.languages.JavaClientCodegen", comments = "Generator version: 7.7.0")
public class TariffSearchPunitiveRelief {
  public static final String SERIALIZED_NAME_RATE = "rate";
  @SerializedName(SERIALIZED_NAME_RATE)
  private TariffSearchRate rate;

  public static final String SERIALIZED_NAME_HS_CODE99 = "hsCode99";
  @SerializedName(SERIALIZED_NAME_HS_CODE99)
  private String hsCode99;

  /**
   * Gets or Sets reliefEffect
   */
  @JsonAdapter(ReliefEffectEnum.Adapter.class)
  public enum ReliefEffectEnum {
    EXEMPTION("EXEMPTION"),
    
    RATE_OVERRIDE("RATE_OVERRIDE"),
    
    OVERRIDE("OVERRIDE");

    private String value;

    ReliefEffectEnum(String value) {
      this.value = value;
    }

    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    public static ReliefEffectEnum fromValue(String value) {
      for (ReliefEffectEnum b : ReliefEffectEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }

    public static class Adapter extends TypeAdapter<ReliefEffectEnum> {
      @Override
      public void write(final JsonWriter jsonWriter, final ReliefEffectEnum enumeration) throws IOException {
        jsonWriter.value(enumeration.getValue());
      }

      @Override
      public ReliefEffectEnum read(final JsonReader jsonReader) throws IOException {
        String value =  jsonReader.nextString();
        return ReliefEffectEnum.fromValue(value);
      }
    }

    public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      String value = jsonElement.getAsString();
      ReliefEffectEnum.fromValue(value);
    }
  }

  public static final String SERIALIZED_NAME_RELIEF_EFFECT = "reliefEffect";
  @SerializedName(SERIALIZED_NAME_RELIEF_EFFECT)
  private ReliefEffectEnum reliefEffect;

  public static final String SERIALIZED_NAME_APPLICABILITY_SUMMARY = "applicabilitySummary";
  @SerializedName(SERIALIZED_NAME_APPLICABILITY_SUMMARY)
  private String applicabilitySummary;

  public static final String SERIALIZED_NAME_REQUIRED_PARAMETER = "requiredParameter";
  @SerializedName(SERIALIZED_NAME_REQUIRED_PARAMETER)
  private List<String> requiredParameter;

  /**
   * Gets or Sets status
   */
  @JsonAdapter(StatusEnum.Adapter.class)
  public enum StatusEnum {
    APPLIED("APPLIED"),
    
    NOT_APPLIED("NOT_APPLIED");

    private String value;

    StatusEnum(String value) {
      this.value = value;
    }

    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    public static StatusEnum fromValue(String value) {
      for (StatusEnum b : StatusEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }

    public static class Adapter extends TypeAdapter<StatusEnum> {
      @Override
      public void write(final JsonWriter jsonWriter, final StatusEnum enumeration) throws IOException {
        jsonWriter.value(enumeration.getValue());
      }

      @Override
      public StatusEnum read(final JsonReader jsonReader) throws IOException {
        String value =  jsonReader.nextString();
        return StatusEnum.fromValue(value);
      }
    }

    public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      String value = jsonElement.getAsString();
      StatusEnum.fromValue(value);
    }
  }

  public static final String SERIALIZED_NAME_STATUS = "status";
  @SerializedName(SERIALIZED_NAME_STATUS)
  private StatusEnum status;

  public TariffSearchPunitiveRelief() {
  }

  public TariffSearchPunitiveRelief rate(TariffSearchRate rate) {
    this.rate = rate;
    return this;
  }

  /**
   * Get rate
   * @return rate
   */
  @javax.annotation.Nullable
  public TariffSearchRate getRate() {
    return rate;
  }

  public void setRate(TariffSearchRate rate) {
    this.rate = rate;
  }


  public TariffSearchPunitiveRelief hsCode99(String hsCode99) {
    this.hsCode99 = hsCode99;
    return this;
  }

  /**
   * Get hsCode99
   * @return hsCode99
   */
  @javax.annotation.Nullable
  public String getHsCode99() {
    return hsCode99;
  }

  public void setHsCode99(String hsCode99) {
    this.hsCode99 = hsCode99;
  }


  public TariffSearchPunitiveRelief reliefEffect(ReliefEffectEnum reliefEffect) {
    this.reliefEffect = reliefEffect;
    return this;
  }

  /**
   * Get reliefEffect
   * @return reliefEffect
   */
  @javax.annotation.Nullable
  public ReliefEffectEnum getReliefEffect() {
    return reliefEffect;
  }

  public void setReliefEffect(ReliefEffectEnum reliefEffect) {
    this.reliefEffect = reliefEffect;
  }


  public TariffSearchPunitiveRelief applicabilitySummary(String applicabilitySummary) {
    this.applicabilitySummary = applicabilitySummary;
    return this;
  }

  /**
   * Get applicabilitySummary
   * @return applicabilitySummary
   */
  @javax.annotation.Nullable
  public String getApplicabilitySummary() {
    return applicabilitySummary;
  }

  public void setApplicabilitySummary(String applicabilitySummary) {
    this.applicabilitySummary = applicabilitySummary;
  }


  public TariffSearchPunitiveRelief requiredParameter(List<String> requiredParameter) {
    this.requiredParameter = requiredParameter;
    return this;
  }

  public TariffSearchPunitiveRelief addRequiredParameterItem(String requiredParameterItem) {
    if (this.requiredParameter == null) {
      this.requiredParameter = new ArrayList<>();
    }
    this.requiredParameter.add(requiredParameterItem);
    return this;
  }

  /**
   * The &#x60;exemptions&#x60; claims this relief needs.
   * @return requiredParameter
   */
  @javax.annotation.Nullable
  public List<String> getRequiredParameter() {
    return requiredParameter;
  }

  public void setRequiredParameter(List<String> requiredParameter) {
    this.requiredParameter = requiredParameter;
  }


  public TariffSearchPunitiveRelief status(StatusEnum status) {
    this.status = status;
    return this;
  }

  /**
   * Get status
   * @return status
   */
  @javax.annotation.Nullable
  public StatusEnum getStatus() {
    return status;
  }

  public void setStatus(StatusEnum status) {
    this.status = status;
  }

  /**
   * A container for additional, undeclared properties.
   * This is a holder for any undeclared properties as specified with
   * the 'additionalProperties' keyword in the OAS document.
   */
  private Map<String, Object> additionalProperties;

  /**
   * Set the additional (undeclared) property with the specified name and value.
   * If the property does not already exist, create it otherwise replace it.
   *
   * @param key name of the property
   * @param value value of the property
   * @return the TariffSearchPunitiveRelief instance itself
   */
  public TariffSearchPunitiveRelief putAdditionalProperty(String key, Object value) {
    if (this.additionalProperties == null) {
        this.additionalProperties = new HashMap<String, Object>();
    }
    this.additionalProperties.put(key, value);
    return this;
  }

  /**
   * Return the additional (undeclared) property.
   *
   * @return a map of objects
   */
  public Map<String, Object> getAdditionalProperties() {
    return additionalProperties;
  }

  /**
   * Return the additional (undeclared) property with the specified name.
   *
   * @param key name of the property
   * @return an object
   */
  public Object getAdditionalProperty(String key) {
    if (this.additionalProperties == null) {
        return null;
    }
    return this.additionalProperties.get(key);
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TariffSearchPunitiveRelief tariffSearchPunitiveRelief = (TariffSearchPunitiveRelief) o;
    return Objects.equals(this.rate, tariffSearchPunitiveRelief.rate) &&
        Objects.equals(this.hsCode99, tariffSearchPunitiveRelief.hsCode99) &&
        Objects.equals(this.reliefEffect, tariffSearchPunitiveRelief.reliefEffect) &&
        Objects.equals(this.applicabilitySummary, tariffSearchPunitiveRelief.applicabilitySummary) &&
        Objects.equals(this.requiredParameter, tariffSearchPunitiveRelief.requiredParameter) &&
        Objects.equals(this.status, tariffSearchPunitiveRelief.status)&&
        Objects.equals(this.additionalProperties, tariffSearchPunitiveRelief.additionalProperties);
  }

  @Override
  public int hashCode() {
    return Objects.hash(rate, hsCode99, reliefEffect, applicabilitySummary, requiredParameter, status, additionalProperties);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class TariffSearchPunitiveRelief {\n");
    sb.append("    rate: ").append(toIndentedString(rate)).append("\n");
    sb.append("    hsCode99: ").append(toIndentedString(hsCode99)).append("\n");
    sb.append("    reliefEffect: ").append(toIndentedString(reliefEffect)).append("\n");
    sb.append("    applicabilitySummary: ").append(toIndentedString(applicabilitySummary)).append("\n");
    sb.append("    requiredParameter: ").append(toIndentedString(requiredParameter)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("    additionalProperties: ").append(toIndentedString(additionalProperties)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }


  public static HashSet<String> openapiFields;
  public static HashSet<String> openapiRequiredFields;

  static {
    // a set of all properties/fields (JSON key names)
    openapiFields = new HashSet<String>();
    openapiFields.add("rate");
    openapiFields.add("hsCode99");
    openapiFields.add("reliefEffect");
    openapiFields.add("applicabilitySummary");
    openapiFields.add("requiredParameter");
    openapiFields.add("status");

    // a set of required properties/fields (JSON key names)
    openapiRequiredFields = new HashSet<String>();
  }

  /**
   * Validates the JSON Element and throws an exception if issues found
   *
   * @param jsonElement JSON Element
   * @throws IOException if the JSON Element is invalid with respect to TariffSearchPunitiveRelief
   */
  public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      if (jsonElement == null) {
        if (!TariffSearchPunitiveRelief.openapiRequiredFields.isEmpty()) { // has required fields but JSON element is null
          throw new IllegalArgumentException(String.format("The required field(s) %s in TariffSearchPunitiveRelief is not found in the empty JSON string", TariffSearchPunitiveRelief.openapiRequiredFields.toString()));
        }
      }
        JsonObject jsonObj = jsonElement.getAsJsonObject();
      if ((jsonObj.get("hsCode99") != null && !jsonObj.get("hsCode99").isJsonNull()) && !jsonObj.get("hsCode99").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `hsCode99` to be a primitive type in the JSON string but got `%s`", jsonObj.get("hsCode99").toString()));
      }
      if ((jsonObj.get("reliefEffect") != null && !jsonObj.get("reliefEffect").isJsonNull()) && !jsonObj.get("reliefEffect").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `reliefEffect` to be a primitive type in the JSON string but got `%s`", jsonObj.get("reliefEffect").toString()));
      }
      // validate the optional field `reliefEffect`
      if (jsonObj.get("reliefEffect") != null && !jsonObj.get("reliefEffect").isJsonNull()) {
        ReliefEffectEnum.validateJsonElement(jsonObj.get("reliefEffect"));
      }
      if ((jsonObj.get("applicabilitySummary") != null && !jsonObj.get("applicabilitySummary").isJsonNull()) && !jsonObj.get("applicabilitySummary").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `applicabilitySummary` to be a primitive type in the JSON string but got `%s`", jsonObj.get("applicabilitySummary").toString()));
      }
      // ensure the optional json data is an array if present
      if (jsonObj.get("requiredParameter") != null && !jsonObj.get("requiredParameter").isJsonNull() && !jsonObj.get("requiredParameter").isJsonArray()) {
        throw new IllegalArgumentException(String.format("Expected the field `requiredParameter` to be an array in the JSON string but got `%s`", jsonObj.get("requiredParameter").toString()));
      }
      if ((jsonObj.get("status") != null && !jsonObj.get("status").isJsonNull()) && !jsonObj.get("status").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `status` to be a primitive type in the JSON string but got `%s`", jsonObj.get("status").toString()));
      }
      // validate the optional field `status`
      if (jsonObj.get("status") != null && !jsonObj.get("status").isJsonNull()) {
        StatusEnum.validateJsonElement(jsonObj.get("status"));
      }
  }

  public static class CustomTypeAdapterFactory implements TypeAdapterFactory {
    @SuppressWarnings("unchecked")
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
       if (!TariffSearchPunitiveRelief.class.isAssignableFrom(type.getRawType())) {
         return null; // this class only serializes 'TariffSearchPunitiveRelief' and its subtypes
       }
       final TypeAdapter<JsonElement> elementAdapter = gson.getAdapter(JsonElement.class);
       final TypeAdapter<TariffSearchPunitiveRelief> thisAdapter
                        = gson.getDelegateAdapter(this, TypeToken.get(TariffSearchPunitiveRelief.class));

       return (TypeAdapter<T>) new TypeAdapter<TariffSearchPunitiveRelief>() {
           @Override
           public void write(JsonWriter out, TariffSearchPunitiveRelief value) throws IOException {
             JsonObject obj = thisAdapter.toJsonTree(value).getAsJsonObject();
             obj.remove("additionalProperties");
             // serialize additional properties
             if (value.getAdditionalProperties() != null) {
               for (Map.Entry<String, Object> entry : value.getAdditionalProperties().entrySet()) {
                 if (entry.getValue() instanceof String)
                   obj.addProperty(entry.getKey(), (String) entry.getValue());
                 else if (entry.getValue() instanceof Number)
                   obj.addProperty(entry.getKey(), (Number) entry.getValue());
                 else if (entry.getValue() instanceof Boolean)
                   obj.addProperty(entry.getKey(), (Boolean) entry.getValue());
                 else if (entry.getValue() instanceof Character)
                   obj.addProperty(entry.getKey(), (Character) entry.getValue());
                 else {
                   JsonElement jsonElement = gson.toJsonTree(entry.getValue());
                   if (jsonElement.isJsonArray()) {
                     obj.add(entry.getKey(), jsonElement.getAsJsonArray());
                   } else {
                     obj.add(entry.getKey(), jsonElement.getAsJsonObject());
                   }
                 }
               }
             }
             elementAdapter.write(out, obj);
           }

           @Override
           public TariffSearchPunitiveRelief read(JsonReader in) throws IOException {
             JsonElement jsonElement = elementAdapter.read(in);
             validateJsonElement(jsonElement);
             JsonObject jsonObj = jsonElement.getAsJsonObject();
             // store additional fields in the deserialized instance
             TariffSearchPunitiveRelief instance = thisAdapter.fromJsonTree(jsonObj);
             for (Map.Entry<String, JsonElement> entry : jsonObj.entrySet()) {
               if (!openapiFields.contains(entry.getKey())) {
                 if (entry.getValue().isJsonPrimitive()) { // primitive type
                   if (entry.getValue().getAsJsonPrimitive().isString())
                     instance.putAdditionalProperty(entry.getKey(), entry.getValue().getAsString());
                   else if (entry.getValue().getAsJsonPrimitive().isNumber())
                     instance.putAdditionalProperty(entry.getKey(), entry.getValue().getAsNumber());
                   else if (entry.getValue().getAsJsonPrimitive().isBoolean())
                     instance.putAdditionalProperty(entry.getKey(), entry.getValue().getAsBoolean());
                   else
                     throw new IllegalArgumentException(String.format("The field `%s` has unknown primitive type. Value: %s", entry.getKey(), entry.getValue().toString()));
                 } else if (entry.getValue().isJsonArray()) {
                     instance.putAdditionalProperty(entry.getKey(), gson.fromJson(entry.getValue(), List.class));
                 } else { // JSON object
                     instance.putAdditionalProperty(entry.getKey(), gson.fromJson(entry.getValue(), HashMap.class));
                 }
               }
             }
             return instance;
           }

       }.nullSafe();
    }
  }

  /**
   * Create an instance of TariffSearchPunitiveRelief given an JSON string
   *
   * @param jsonString JSON string
   * @return An instance of TariffSearchPunitiveRelief
   * @throws IOException if the JSON string is invalid with respect to TariffSearchPunitiveRelief
   */
  public static TariffSearchPunitiveRelief fromJson(String jsonString) throws IOException {
    return JSON.getGson().fromJson(jsonString, TariffSearchPunitiveRelief.class);
  }

  /**
   * Convert an instance of TariffSearchPunitiveRelief to an JSON string
   *
   * @return JSON string
   */
  public String toJson() {
    return JSON.getGson().toJson(this);
  }
}

