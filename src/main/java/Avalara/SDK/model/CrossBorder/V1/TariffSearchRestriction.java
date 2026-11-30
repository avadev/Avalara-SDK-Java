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
import com.google.gson.TypeAdapter;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.Arrays;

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
 * One import, export or carrier restriction at the destination. Only the commonest fields are listed. PGA determinations and UFLPA risk records carry further explanatory fields, which are returned as they are. 
 */
@javax.annotation.Generated(value = "org.openapitools.codegen.languages.JavaClientCodegen", comments = "Generator version: 7.7.0")
public class TariffSearchRestriction {
  public static final String SERIALIZED_NAME_TYPE = "type";
  @SerializedName(SERIALIZED_NAME_TYPE)
  private String type;

  public static final String SERIALIZED_NAME_REGULATION = "regulation";
  @SerializedName(SERIALIZED_NAME_REGULATION)
  private String regulation;

  public static final String SERIALIZED_NAME_COMPLIANCE_MESSAGE = "complianceMessage";
  @SerializedName(SERIALIZED_NAME_COMPLIANCE_MESSAGE)
  private String complianceMessage;

  public static final String SERIALIZED_NAME_CONDITION = "condition";
  @SerializedName(SERIALIZED_NAME_CONDITION)
  private String condition;

  public static final String SERIALIZED_NAME_HS_CODE = "hsCode";
  @SerializedName(SERIALIZED_NAME_HS_CODE)
  private String hsCode;

  public static final String SERIALIZED_NAME_GOVERNMENT_AGENCY = "governmentAgency";
  @SerializedName(SERIALIZED_NAME_GOVERNMENT_AGENCY)
  private String governmentAgency;

  public static final String SERIALIZED_NAME_PGA_CODE = "pgaCode";
  @SerializedName(SERIALIZED_NAME_PGA_CODE)
  private String pgaCode;

  public static final String SERIALIZED_NAME_AGENCY_CODE = "agencyCode";
  @SerializedName(SERIALIZED_NAME_AGENCY_CODE)
  private String agencyCode;

  public static final String SERIALIZED_NAME_PROGRAM_CODE = "programCode";
  @SerializedName(SERIALIZED_NAME_PROGRAM_CODE)
  private String programCode;

  public static final String SERIALIZED_NAME_RECORD_TYPE = "recordType";
  @SerializedName(SERIALIZED_NAME_RECORD_TYPE)
  private String recordType;

  public TariffSearchRestriction() {
  }

  public TariffSearchRestriction type(String type) {
    this.type = type;
    return this;
  }

  /**
   * Get type
   * @return type
   */
  @javax.annotation.Nullable
  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }


  public TariffSearchRestriction regulation(String regulation) {
    this.regulation = regulation;
    return this;
  }

  /**
   * PROHIBITED, RESTRICTED, LICENCE or DOCUMENT.
   * @return regulation
   */
  @javax.annotation.Nullable
  public String getRegulation() {
    return regulation;
  }

  public void setRegulation(String regulation) {
    this.regulation = regulation;
  }


  public TariffSearchRestriction complianceMessage(String complianceMessage) {
    this.complianceMessage = complianceMessage;
    return this;
  }

  /**
   * Get complianceMessage
   * @return complianceMessage
   */
  @javax.annotation.Nullable
  public String getComplianceMessage() {
    return complianceMessage;
  }

  public void setComplianceMessage(String complianceMessage) {
    this.complianceMessage = complianceMessage;
  }


  public TariffSearchRestriction condition(String condition) {
    this.condition = condition;
    return this;
  }

  /**
   * If present, the restriction applies only when this condition holds.
   * @return condition
   */
  @javax.annotation.Nullable
  public String getCondition() {
    return condition;
  }

  public void setCondition(String condition) {
    this.condition = condition;
  }


  public TariffSearchRestriction hsCode(String hsCode) {
    this.hsCode = hsCode;
    return this;
  }

  /**
   * Get hsCode
   * @return hsCode
   */
  @javax.annotation.Nullable
  public String getHsCode() {
    return hsCode;
  }

  public void setHsCode(String hsCode) {
    this.hsCode = hsCode;
  }


  public TariffSearchRestriction governmentAgency(String governmentAgency) {
    this.governmentAgency = governmentAgency;
    return this;
  }

  /**
   * Get governmentAgency
   * @return governmentAgency
   */
  @javax.annotation.Nullable
  public String getGovernmentAgency() {
    return governmentAgency;
  }

  public void setGovernmentAgency(String governmentAgency) {
    this.governmentAgency = governmentAgency;
  }


  public TariffSearchRestriction pgaCode(String pgaCode) {
    this.pgaCode = pgaCode;
    return this;
  }

  /**
   * Get pgaCode
   * @return pgaCode
   */
  @javax.annotation.Nullable
  public String getPgaCode() {
    return pgaCode;
  }

  public void setPgaCode(String pgaCode) {
    this.pgaCode = pgaCode;
  }


  public TariffSearchRestriction agencyCode(String agencyCode) {
    this.agencyCode = agencyCode;
    return this;
  }

  /**
   * Get agencyCode
   * @return agencyCode
   */
  @javax.annotation.Nullable
  public String getAgencyCode() {
    return agencyCode;
  }

  public void setAgencyCode(String agencyCode) {
    this.agencyCode = agencyCode;
  }


  public TariffSearchRestriction programCode(String programCode) {
    this.programCode = programCode;
    return this;
  }

  /**
   * Get programCode
   * @return programCode
   */
  @javax.annotation.Nullable
  public String getProgramCode() {
    return programCode;
  }

  public void setProgramCode(String programCode) {
    this.programCode = programCode;
  }


  public TariffSearchRestriction recordType(String recordType) {
    this.recordType = recordType;
    return this;
  }

  /**
   * Get recordType
   * @return recordType
   */
  @javax.annotation.Nullable
  public String getRecordType() {
    return recordType;
  }

  public void setRecordType(String recordType) {
    this.recordType = recordType;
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
   * @return the TariffSearchRestriction instance itself
   */
  public TariffSearchRestriction putAdditionalProperty(String key, Object value) {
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
    TariffSearchRestriction tariffSearchRestriction = (TariffSearchRestriction) o;
    return Objects.equals(this.type, tariffSearchRestriction.type) &&
        Objects.equals(this.regulation, tariffSearchRestriction.regulation) &&
        Objects.equals(this.complianceMessage, tariffSearchRestriction.complianceMessage) &&
        Objects.equals(this.condition, tariffSearchRestriction.condition) &&
        Objects.equals(this.hsCode, tariffSearchRestriction.hsCode) &&
        Objects.equals(this.governmentAgency, tariffSearchRestriction.governmentAgency) &&
        Objects.equals(this.pgaCode, tariffSearchRestriction.pgaCode) &&
        Objects.equals(this.agencyCode, tariffSearchRestriction.agencyCode) &&
        Objects.equals(this.programCode, tariffSearchRestriction.programCode) &&
        Objects.equals(this.recordType, tariffSearchRestriction.recordType)&&
        Objects.equals(this.additionalProperties, tariffSearchRestriction.additionalProperties);
  }

  @Override
  public int hashCode() {
    return Objects.hash(type, regulation, complianceMessage, condition, hsCode, governmentAgency, pgaCode, agencyCode, programCode, recordType, additionalProperties);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class TariffSearchRestriction {\n");
    sb.append("    type: ").append(toIndentedString(type)).append("\n");
    sb.append("    regulation: ").append(toIndentedString(regulation)).append("\n");
    sb.append("    complianceMessage: ").append(toIndentedString(complianceMessage)).append("\n");
    sb.append("    condition: ").append(toIndentedString(condition)).append("\n");
    sb.append("    hsCode: ").append(toIndentedString(hsCode)).append("\n");
    sb.append("    governmentAgency: ").append(toIndentedString(governmentAgency)).append("\n");
    sb.append("    pgaCode: ").append(toIndentedString(pgaCode)).append("\n");
    sb.append("    agencyCode: ").append(toIndentedString(agencyCode)).append("\n");
    sb.append("    programCode: ").append(toIndentedString(programCode)).append("\n");
    sb.append("    recordType: ").append(toIndentedString(recordType)).append("\n");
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
    openapiFields.add("type");
    openapiFields.add("regulation");
    openapiFields.add("complianceMessage");
    openapiFields.add("condition");
    openapiFields.add("hsCode");
    openapiFields.add("governmentAgency");
    openapiFields.add("pgaCode");
    openapiFields.add("agencyCode");
    openapiFields.add("programCode");
    openapiFields.add("recordType");

    // a set of required properties/fields (JSON key names)
    openapiRequiredFields = new HashSet<String>();
  }

  /**
   * Validates the JSON Element and throws an exception if issues found
   *
   * @param jsonElement JSON Element
   * @throws IOException if the JSON Element is invalid with respect to TariffSearchRestriction
   */
  public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      if (jsonElement == null) {
        if (!TariffSearchRestriction.openapiRequiredFields.isEmpty()) { // has required fields but JSON element is null
          throw new IllegalArgumentException(String.format("The required field(s) %s in TariffSearchRestriction is not found in the empty JSON string", TariffSearchRestriction.openapiRequiredFields.toString()));
        }
      }
        JsonObject jsonObj = jsonElement.getAsJsonObject();
      if ((jsonObj.get("type") != null && !jsonObj.get("type").isJsonNull()) && !jsonObj.get("type").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `type` to be a primitive type in the JSON string but got `%s`", jsonObj.get("type").toString()));
      }
      if ((jsonObj.get("regulation") != null && !jsonObj.get("regulation").isJsonNull()) && !jsonObj.get("regulation").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `regulation` to be a primitive type in the JSON string but got `%s`", jsonObj.get("regulation").toString()));
      }
      if ((jsonObj.get("complianceMessage") != null && !jsonObj.get("complianceMessage").isJsonNull()) && !jsonObj.get("complianceMessage").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `complianceMessage` to be a primitive type in the JSON string but got `%s`", jsonObj.get("complianceMessage").toString()));
      }
      if ((jsonObj.get("condition") != null && !jsonObj.get("condition").isJsonNull()) && !jsonObj.get("condition").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `condition` to be a primitive type in the JSON string but got `%s`", jsonObj.get("condition").toString()));
      }
      if ((jsonObj.get("hsCode") != null && !jsonObj.get("hsCode").isJsonNull()) && !jsonObj.get("hsCode").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `hsCode` to be a primitive type in the JSON string but got `%s`", jsonObj.get("hsCode").toString()));
      }
      if ((jsonObj.get("governmentAgency") != null && !jsonObj.get("governmentAgency").isJsonNull()) && !jsonObj.get("governmentAgency").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `governmentAgency` to be a primitive type in the JSON string but got `%s`", jsonObj.get("governmentAgency").toString()));
      }
      if ((jsonObj.get("pgaCode") != null && !jsonObj.get("pgaCode").isJsonNull()) && !jsonObj.get("pgaCode").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `pgaCode` to be a primitive type in the JSON string but got `%s`", jsonObj.get("pgaCode").toString()));
      }
      if ((jsonObj.get("agencyCode") != null && !jsonObj.get("agencyCode").isJsonNull()) && !jsonObj.get("agencyCode").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `agencyCode` to be a primitive type in the JSON string but got `%s`", jsonObj.get("agencyCode").toString()));
      }
      if ((jsonObj.get("programCode") != null && !jsonObj.get("programCode").isJsonNull()) && !jsonObj.get("programCode").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `programCode` to be a primitive type in the JSON string but got `%s`", jsonObj.get("programCode").toString()));
      }
      if ((jsonObj.get("recordType") != null && !jsonObj.get("recordType").isJsonNull()) && !jsonObj.get("recordType").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `recordType` to be a primitive type in the JSON string but got `%s`", jsonObj.get("recordType").toString()));
      }
  }

  public static class CustomTypeAdapterFactory implements TypeAdapterFactory {
    @SuppressWarnings("unchecked")
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
       if (!TariffSearchRestriction.class.isAssignableFrom(type.getRawType())) {
         return null; // this class only serializes 'TariffSearchRestriction' and its subtypes
       }
       final TypeAdapter<JsonElement> elementAdapter = gson.getAdapter(JsonElement.class);
       final TypeAdapter<TariffSearchRestriction> thisAdapter
                        = gson.getDelegateAdapter(this, TypeToken.get(TariffSearchRestriction.class));

       return (TypeAdapter<T>) new TypeAdapter<TariffSearchRestriction>() {
           @Override
           public void write(JsonWriter out, TariffSearchRestriction value) throws IOException {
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
           public TariffSearchRestriction read(JsonReader in) throws IOException {
             JsonElement jsonElement = elementAdapter.read(in);
             validateJsonElement(jsonElement);
             JsonObject jsonObj = jsonElement.getAsJsonObject();
             // store additional fields in the deserialized instance
             TariffSearchRestriction instance = thisAdapter.fromJsonTree(jsonObj);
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
   * Create an instance of TariffSearchRestriction given an JSON string
   *
   * @param jsonString JSON string
   * @return An instance of TariffSearchRestriction
   * @throws IOException if the JSON string is invalid with respect to TariffSearchRestriction
   */
  public static TariffSearchRestriction fromJson(String jsonString) throws IOException {
    return JSON.getGson().fromJson(jsonString, TariffSearchRestriction.class);
  }

  /**
   * Convert an instance of TariffSearchRestriction to an JSON string
   *
   * @return JSON string
   */
  public String toJson() {
    return JSON.getGson().toJson(this);
  }
}

