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
import java.net.URI;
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
 * RFC 9457 problem details, returned by every endpoint on every error status.
 */
@javax.annotation.Generated(value = "org.openapitools.codegen.languages.JavaClientCodegen", comments = "Generator version: 7.7.0")
public class Problem {
  public static final String SERIALIZED_NAME_TYPE = "type";
  @SerializedName(SERIALIZED_NAME_TYPE)
  private URI type;

  public static final String SERIALIZED_NAME_TITLE = "title";
  @SerializedName(SERIALIZED_NAME_TITLE)
  private String title;

  public static final String SERIALIZED_NAME_STATUS = "status";
  @SerializedName(SERIALIZED_NAME_STATUS)
  private Integer status;

  public static final String SERIALIZED_NAME_DETAIL = "detail";
  @SerializedName(SERIALIZED_NAME_DETAIL)
  private String detail;

  public static final String SERIALIZED_NAME_INSTANCE = "instance";
  @SerializedName(SERIALIZED_NAME_INSTANCE)
  private String instance;

  /**
   * Stable, machine-readable, and safe to branch on. New codes may be added over time, so handle an unrecognised &#x60;code&#x60; by its HTTP &#x60;status&#x60;.  | Code | Status | Number | Meaning | |---|---|---|---| | &#x60;invalidRequest&#x60; | 400 | 3070 | Malformed JSON, a schema violation, or a non-blank &#x60;destinationRegion&#x60; for a destination other than &#x60;US&#x60;/&#x60;CA&#x60; | | &#x60;missingCommodity&#x60; | 400 | 3005 | &#x60;commodity&#x60; or &#x60;commodity.title&#x60; absent | | &#x60;missingParty&#x60; | 400 | 3005 | No party supplied, or a party missing &#x60;name&#x60;/&#x60;partyType&#x60; | | &#x60;destinationRegionRequired&#x60; | 400 | 3005 | Absent or blank for a &#x60;US&#x60; or &#x60;CA&#x60; destination | | &#x60;invalidDestinationRegion&#x60; | 400 | 3070 | For a &#x60;US&#x60; or &#x60;CA&#x60; destination, a region that is not one of that country&#39;s codes (&#x60;NY&#x60; with &#x60;CA&#x60;, &#x60;CA-ON&#x60;) | | &#x60;unauthorized&#x60; | 401 | 3034 | Missing, expired, or invalid credentials | | &#x60;forbidden&#x60; | 403 | 3031 | Credentials valid but the account is not authorized for this operation | | &#x60;notFound&#x60; | 404 | 3070 | No endpoint is published at the path | | &#x60;methodNotAllowed&#x60; | 405 | 3070 | The path does not offer the method; &#x60;Allow&#x60; lists what it does | | &#x60;notAcceptable&#x60; | 406 | 3070 | &#x60;Accept&#x60; does not allow &#x60;application/json&#x60; | | &#x60;unsupportedMediaType&#x60; | 415 | 3070 | &#x60;Content-Type&#x60; is not &#x60;application/json&#x60; | | &#x60;insufficientDetail&#x60; | 422 | 3106 | Input understood but too thin to produce a result | | &#x60;unknownCountry&#x60; | 422 | 3107 | Destination country not supported — the same code on every endpoint | | &#x60;unknownHsCode&#x60; | 422 | 3102 | Code absent from the destination schedule | | &#x60;unsupportedRoute&#x60; | 422 | 3104 | The source cannot answer for this trade lane or code | | &#x60;unclassifiableCommodity&#x60; | 422 | 3106 | The classifier declined to place the product — &#x60;mode: enhanced&#x60; on &#x60;/hs-classifications&#x60;, or a &#x60;/calculations&#x60; line without &#x60;hsCode&#x60;. Never returned for &#x60;mode: fast&#x60; | | &#x60;rateLimited&#x60; | 429 | 3004 | Quota exceeded | | &#x60;internalError&#x60; | 500 | 3050 | Unexpected server-side failure | | &#x60;sourceUnavailable&#x60; | 503 | 3209 | A required data source was temporarily unavailable | 
   */
  @JsonAdapter(CodeEnum.Adapter.class)
  public enum CodeEnum {
    INVALID_REQUEST("invalidRequest"),
    
    MISSING_COMMODITY("missingCommodity"),
    
    MISSING_PARTY("missingParty"),
    
    DESTINATION_REGION_REQUIRED("destinationRegionRequired"),
    
    INVALID_DESTINATION_REGION("invalidDestinationRegion"),
    
    UNAUTHORIZED("unauthorized"),
    
    FORBIDDEN("forbidden"),
    
    NOT_FOUND("notFound"),
    
    METHOD_NOT_ALLOWED("methodNotAllowed"),
    
    NOT_ACCEPTABLE("notAcceptable"),
    
    UNSUPPORTED_MEDIA_TYPE("unsupportedMediaType"),
    
    INSUFFICIENT_DETAIL("insufficientDetail"),
    
    UNKNOWN_COUNTRY("unknownCountry"),
    
    UNKNOWN_HS_CODE("unknownHsCode"),
    
    UNSUPPORTED_ROUTE("unsupportedRoute"),
    
    UNCLASSIFIABLE_COMMODITY("unclassifiableCommodity"),
    
    RATE_LIMITED("rateLimited"),
    
    INTERNAL_ERROR("internalError"),
    
    SOURCE_UNAVAILABLE("sourceUnavailable");

    private String value;

    CodeEnum(String value) {
      this.value = value;
    }

    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    public static CodeEnum fromValue(String value) {
      for (CodeEnum b : CodeEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }

    public static class Adapter extends TypeAdapter<CodeEnum> {
      @Override
      public void write(final JsonWriter jsonWriter, final CodeEnum enumeration) throws IOException {
        jsonWriter.value(enumeration.getValue());
      }

      @Override
      public CodeEnum read(final JsonReader jsonReader) throws IOException {
        String value =  jsonReader.nextString();
        return CodeEnum.fromValue(value);
      }
    }

    public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      String value = jsonElement.getAsString();
      CodeEnum.fromValue(value);
    }
  }

  public static final String SERIALIZED_NAME_CODE = "code";
  @SerializedName(SERIALIZED_NAME_CODE)
  private CodeEnum code;

  public static final String SERIALIZED_NAME_NUMBER = "number";
  @SerializedName(SERIALIZED_NAME_NUMBER)
  private Integer number;

  public Problem() {
  }

  public Problem type(URI type) {
    this.type = type;
    return this;
  }

  /**
   * Get type
   * @return type
   */
  @javax.annotation.Nonnull
  public URI getType() {
    return type;
  }

  public void setType(URI type) {
    this.type = type;
  }


  public Problem title(String title) {
    this.title = title;
    return this;
  }

  /**
   * Get title
   * @return title
   */
  @javax.annotation.Nonnull
  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }


  public Problem status(Integer status) {
    this.status = status;
    return this;
  }

  /**
   * Get status
   * @return status
   */
  @javax.annotation.Nonnull
  public Integer getStatus() {
    return status;
  }

  public void setStatus(Integer status) {
    this.status = status;
  }


  public Problem detail(String detail) {
    this.detail = detail;
    return this;
  }

  /**
   * Get detail
   * @return detail
   */
  @javax.annotation.Nullable
  public String getDetail() {
    return detail;
  }

  public void setDetail(String detail) {
    this.detail = detail;
  }


  public Problem instance(String instance) {
    this.instance = instance;
    return this;
  }

  /**
   * Get instance
   * @return instance
   */
  @javax.annotation.Nullable
  public String getInstance() {
    return instance;
  }

  public void setInstance(String instance) {
    this.instance = instance;
  }


  public Problem code(CodeEnum code) {
    this.code = code;
    return this;
  }

  /**
   * Stable, machine-readable, and safe to branch on. New codes may be added over time, so handle an unrecognised &#x60;code&#x60; by its HTTP &#x60;status&#x60;.  | Code | Status | Number | Meaning | |---|---|---|---| | &#x60;invalidRequest&#x60; | 400 | 3070 | Malformed JSON, a schema violation, or a non-blank &#x60;destinationRegion&#x60; for a destination other than &#x60;US&#x60;/&#x60;CA&#x60; | | &#x60;missingCommodity&#x60; | 400 | 3005 | &#x60;commodity&#x60; or &#x60;commodity.title&#x60; absent | | &#x60;missingParty&#x60; | 400 | 3005 | No party supplied, or a party missing &#x60;name&#x60;/&#x60;partyType&#x60; | | &#x60;destinationRegionRequired&#x60; | 400 | 3005 | Absent or blank for a &#x60;US&#x60; or &#x60;CA&#x60; destination | | &#x60;invalidDestinationRegion&#x60; | 400 | 3070 | For a &#x60;US&#x60; or &#x60;CA&#x60; destination, a region that is not one of that country&#39;s codes (&#x60;NY&#x60; with &#x60;CA&#x60;, &#x60;CA-ON&#x60;) | | &#x60;unauthorized&#x60; | 401 | 3034 | Missing, expired, or invalid credentials | | &#x60;forbidden&#x60; | 403 | 3031 | Credentials valid but the account is not authorized for this operation | | &#x60;notFound&#x60; | 404 | 3070 | No endpoint is published at the path | | &#x60;methodNotAllowed&#x60; | 405 | 3070 | The path does not offer the method; &#x60;Allow&#x60; lists what it does | | &#x60;notAcceptable&#x60; | 406 | 3070 | &#x60;Accept&#x60; does not allow &#x60;application/json&#x60; | | &#x60;unsupportedMediaType&#x60; | 415 | 3070 | &#x60;Content-Type&#x60; is not &#x60;application/json&#x60; | | &#x60;insufficientDetail&#x60; | 422 | 3106 | Input understood but too thin to produce a result | | &#x60;unknownCountry&#x60; | 422 | 3107 | Destination country not supported — the same code on every endpoint | | &#x60;unknownHsCode&#x60; | 422 | 3102 | Code absent from the destination schedule | | &#x60;unsupportedRoute&#x60; | 422 | 3104 | The source cannot answer for this trade lane or code | | &#x60;unclassifiableCommodity&#x60; | 422 | 3106 | The classifier declined to place the product — &#x60;mode: enhanced&#x60; on &#x60;/hs-classifications&#x60;, or a &#x60;/calculations&#x60; line without &#x60;hsCode&#x60;. Never returned for &#x60;mode: fast&#x60; | | &#x60;rateLimited&#x60; | 429 | 3004 | Quota exceeded | | &#x60;internalError&#x60; | 500 | 3050 | Unexpected server-side failure | | &#x60;sourceUnavailable&#x60; | 503 | 3209 | A required data source was temporarily unavailable | 
   * @return code
   */
  @javax.annotation.Nonnull
  public CodeEnum getCode() {
    return code;
  }

  public void setCode(CodeEnum code) {
    this.code = code;
  }


  public Problem number(Integer number) {
    this.number = number;
    return this;
  }

  /**
   * A four-digit Avalara error number, fixed for each &#x60;code&#x60;. Quote it with &#x60;X-Correlation-ID&#x60; in support requests. Several codes share a number — for example &#x60;missingCommodity&#x60;, &#x60;missingParty&#x60; and &#x60;destinationRegionRequired&#x60; are all &#x60;3005&#x60; — so branch on &#x60;code&#x60;, not &#x60;number&#x60;. 
   * @return number
   */
  @javax.annotation.Nonnull
  public Integer getNumber() {
    return number;
  }

  public void setNumber(Integer number) {
    this.number = number;
  }



  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Problem problem = (Problem) o;
    return Objects.equals(this.type, problem.type) &&
        Objects.equals(this.title, problem.title) &&
        Objects.equals(this.status, problem.status) &&
        Objects.equals(this.detail, problem.detail) &&
        Objects.equals(this.instance, problem.instance) &&
        Objects.equals(this.code, problem.code) &&
        Objects.equals(this.number, problem.number);
  }

  @Override
  public int hashCode() {
    return Objects.hash(type, title, status, detail, instance, code, number);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class Problem {\n");
    sb.append("    type: ").append(toIndentedString(type)).append("\n");
    sb.append("    title: ").append(toIndentedString(title)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("    detail: ").append(toIndentedString(detail)).append("\n");
    sb.append("    instance: ").append(toIndentedString(instance)).append("\n");
    sb.append("    code: ").append(toIndentedString(code)).append("\n");
    sb.append("    number: ").append(toIndentedString(number)).append("\n");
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
    openapiFields.add("title");
    openapiFields.add("status");
    openapiFields.add("detail");
    openapiFields.add("instance");
    openapiFields.add("code");
    openapiFields.add("number");

    // a set of required properties/fields (JSON key names)
    openapiRequiredFields = new HashSet<String>();
    openapiRequiredFields.add("type");
    openapiRequiredFields.add("title");
    openapiRequiredFields.add("status");
    openapiRequiredFields.add("code");
    openapiRequiredFields.add("number");
  }

  /**
   * Validates the JSON Element and throws an exception if issues found
   *
   * @param jsonElement JSON Element
   * @throws IOException if the JSON Element is invalid with respect to Problem
   */
  public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      if (jsonElement == null) {
        if (!Problem.openapiRequiredFields.isEmpty()) { // has required fields but JSON element is null
          throw new IllegalArgumentException(String.format("The required field(s) %s in Problem is not found in the empty JSON string", Problem.openapiRequiredFields.toString()));
        }
      }

      Set<Map.Entry<String, JsonElement>> entries = jsonElement.getAsJsonObject().entrySet();
      // check to see if the JSON string contains additional fields
      for (Map.Entry<String, JsonElement> entry : entries) {
        if (!Problem.openapiFields.contains(entry.getKey())) {
          throw new IllegalArgumentException(String.format("The field `%s` in the JSON string is not defined in the `Problem` properties. JSON: %s", entry.getKey(), jsonElement.toString()));
        }
      }

      // check to make sure all required properties/fields are present in the JSON string
      for (String requiredField : Problem.openapiRequiredFields) {
        if (jsonElement.getAsJsonObject().get(requiredField) == null) {
          throw new IllegalArgumentException(String.format("The required field `%s` is not found in the JSON string: %s", requiredField, jsonElement.toString()));
        }
      }
        JsonObject jsonObj = jsonElement.getAsJsonObject();
      if (!jsonObj.get("type").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `type` to be a primitive type in the JSON string but got `%s`", jsonObj.get("type").toString()));
      }
      if (!jsonObj.get("title").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `title` to be a primitive type in the JSON string but got `%s`", jsonObj.get("title").toString()));
      }
      if ((jsonObj.get("detail") != null && !jsonObj.get("detail").isJsonNull()) && !jsonObj.get("detail").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `detail` to be a primitive type in the JSON string but got `%s`", jsonObj.get("detail").toString()));
      }
      if ((jsonObj.get("instance") != null && !jsonObj.get("instance").isJsonNull()) && !jsonObj.get("instance").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `instance` to be a primitive type in the JSON string but got `%s`", jsonObj.get("instance").toString()));
      }
      if (!jsonObj.get("code").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `code` to be a primitive type in the JSON string but got `%s`", jsonObj.get("code").toString()));
      }
      // validate the required field `code`
      CodeEnum.validateJsonElement(jsonObj.get("code"));
  }

  public static class CustomTypeAdapterFactory implements TypeAdapterFactory {
    @SuppressWarnings("unchecked")
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
       if (!Problem.class.isAssignableFrom(type.getRawType())) {
         return null; // this class only serializes 'Problem' and its subtypes
       }
       final TypeAdapter<JsonElement> elementAdapter = gson.getAdapter(JsonElement.class);
       final TypeAdapter<Problem> thisAdapter
                        = gson.getDelegateAdapter(this, TypeToken.get(Problem.class));

       return (TypeAdapter<T>) new TypeAdapter<Problem>() {
           @Override
           public void write(JsonWriter out, Problem value) throws IOException {
             JsonObject obj = thisAdapter.toJsonTree(value).getAsJsonObject();
             elementAdapter.write(out, obj);
           }

           @Override
           public Problem read(JsonReader in) throws IOException {
             JsonElement jsonElement = elementAdapter.read(in);
             validateJsonElement(jsonElement);
             return thisAdapter.fromJsonTree(jsonElement);
           }

       }.nullSafe();
    }
  }

  /**
   * Create an instance of Problem given an JSON string
   *
   * @param jsonString JSON string
   * @return An instance of Problem
   * @throws IOException if the JSON string is invalid with respect to Problem
   */
  public static Problem fromJson(String jsonString) throws IOException {
    return JSON.getGson().fromJson(jsonString, Problem.class);
  }

  /**
   * Convert an instance of Problem to an JSON string
   *
   * @return JSON string
   */
  public String toJson() {
    return JSON.getGson().toJson(this);
  }
}

