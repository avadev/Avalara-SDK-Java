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
import Avalara.SDK.model.CrossBorder.V1.CalculationRequestItem;
import Avalara.SDK.model.CrossBorder.V1.RegionCode;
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
 * CalculationRequest
 */
@javax.annotation.Generated(value = "org.openapitools.codegen.languages.JavaClientCodegen", comments = "Generator version: 7.7.0")
public class CalculationRequest {
  public static final String SERIALIZED_NAME_DESTINATION_COUNTRY = "destinationCountry";
  @SerializedName(SERIALIZED_NAME_DESTINATION_COUNTRY)
  private String destinationCountry;

  public static final String SERIALIZED_NAME_DESTINATION_REGION = "destinationRegion";
  @SerializedName(SERIALIZED_NAME_DESTINATION_REGION)
  private RegionCode destinationRegion;

  public static final String SERIALIZED_NAME_SHIP_FROM = "shipFrom";
  @SerializedName(SERIALIZED_NAME_SHIP_FROM)
  private String shipFrom;

  public static final String SERIALIZED_NAME_CURRENCY = "currency";
  @SerializedName(SERIALIZED_NAME_CURRENCY)
  private String currency = "USD";

  public static final String SERIALIZED_NAME_SHIPPING_COST = "shippingCost";
  @SerializedName(SERIALIZED_NAME_SHIPPING_COST)
  private String shippingCost;

  public static final String SERIALIZED_NAME_HANDLING_COST = "handlingCost";
  @SerializedName(SERIALIZED_NAME_HANDLING_COST)
  private String handlingCost;

  public static final String SERIALIZED_NAME_INSURANCE_COST = "insuranceCost";
  @SerializedName(SERIALIZED_NAME_INSURANCE_COST)
  private String insuranceCost;

  public static final String SERIALIZED_NAME_NATURE_TYPE = "natureType";
  @SerializedName(SERIALIZED_NAME_NATURE_TYPE)
  private String natureType;

  public static final String SERIALIZED_NAME_ITEMS = "items";
  @SerializedName(SERIALIZED_NAME_ITEMS)
  private List<CalculationRequestItem> items;

  public CalculationRequest() {
  }

  public CalculationRequest destinationCountry(String destinationCountry) {
    this.destinationCountry = destinationCountry;
    return this;
  }

  /**
   * ISO 3166-1 alpha-2.
   * @return destinationCountry
   */
  @javax.annotation.Nonnull
  public String getDestinationCountry() {
    return destinationCountry;
  }

  public void setDestinationCountry(String destinationCountry) {
    this.destinationCountry = destinationCountry;
  }


  public CalculationRequest destinationRegion(RegionCode destinationRegion) {
    this.destinationRegion = destinationRegion;
    return this;
  }

  /**
   * State or province of the destination. **Applies to &#x60;US&#x60; and &#x60;CA&#x60; only** — do not supply it for any other destination country: there any non-blank value is rejected with &#x60;400 invalidRequest&#x60;, and a blank one is ignored. For &#x60;US&#x60; and &#x60;CA&#x60; it must be one of that country&#39;s &#x60;RegionCode&#x60; values, matched case-insensitively; anything else — including a country-prefixed &#x60;CA-ON&#x60; — is rejected with &#x60;400 invalidDestinationRegion&#x60;, and a blank value counts as omitted.  | &#x60;destinationCountry&#x60; | &#x60;destinationRegion&#x60; | |---|---| | &#x60;CA&#x60; | **Required.** Provincial tax (GST/HST/QST) cannot be resolved without it. | | &#x60;US&#x60; | **Required.** State sales tax cannot be resolved without it. | | anything else | Must not be supplied. |  Required for both, so no US or CA calculation can silently omit sub-national tax: omitting it is rejected with &#x60;400 destinationRegionRequired&#x60; rather than returning an under-assessed total.  The US/CA requirement is enforced server-side. The schema expresses it with an &#x60;if&#x60;/&#x60;then&#x60; conditional, which some code generators silently drop — do not rely on generated clients to enforce it. 
   * @return destinationRegion
   */
  @javax.annotation.Nullable
  public RegionCode getDestinationRegion() {
    return destinationRegion;
  }

  public void setDestinationRegion(RegionCode destinationRegion) {
    this.destinationRegion = destinationRegion;
  }


  public CalculationRequest shipFrom(String shipFrom) {
    this.shipFrom = shipFrom;
    return this;
  }

  /**
   * ISO 3166-1 alpha-2.
   * @return shipFrom
   */
  @javax.annotation.Nonnull
  public String getShipFrom() {
    return shipFrom;
  }

  public void setShipFrom(String shipFrom) {
    this.shipFrom = shipFrom;
  }


  public CalculationRequest currency(String currency) {
    this.currency = currency;
    return this;
  }

  /**
   * ISO 4217. Defaults to &#x60;USD&#x60; when omitted.
   * @return currency
   */
  @javax.annotation.Nonnull
  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String currency) {
    this.currency = currency;
  }


  public CalculationRequest shippingCost(String shippingCost) {
    this.shippingCost = shippingCost;
    return this;
  }

  /**
   * Non-negative decimal string, up to 4 decimal places.  Never a JSON number — &#x60;20.00&#x60; parses to &#x60;20&#x60;, losing scale, and float arithmetic breaks reconciliation against a broker&#39;s figures.  Negative values are rejected. No monetary field in this API is signed: declared values and shipment costs cannot be negative, and duty relief or preferential treatment is expressed as a lower rate rather than a negative cost component. 
   * @return shippingCost
   */
  @javax.annotation.Nullable
  public String getShippingCost() {
    return shippingCost;
  }

  public void setShippingCost(String shippingCost) {
    this.shippingCost = shippingCost;
  }


  public CalculationRequest handlingCost(String handlingCost) {
    this.handlingCost = handlingCost;
    return this;
  }

  /**
   * Non-negative decimal string, up to 4 decimal places.  Never a JSON number — &#x60;20.00&#x60; parses to &#x60;20&#x60;, losing scale, and float arithmetic breaks reconciliation against a broker&#39;s figures.  Negative values are rejected. No monetary field in this API is signed: declared values and shipment costs cannot be negative, and duty relief or preferential treatment is expressed as a lower rate rather than a negative cost component. 
   * @return handlingCost
   */
  @javax.annotation.Nullable
  public String getHandlingCost() {
    return handlingCost;
  }

  public void setHandlingCost(String handlingCost) {
    this.handlingCost = handlingCost;
  }


  public CalculationRequest insuranceCost(String insuranceCost) {
    this.insuranceCost = insuranceCost;
    return this;
  }

  /**
   * Non-negative decimal string, up to 4 decimal places.  Never a JSON number — &#x60;20.00&#x60; parses to &#x60;20&#x60;, losing scale, and float arithmetic breaks reconciliation against a broker&#39;s figures.  Negative values are rejected. No monetary field in this API is signed: declared values and shipment costs cannot be negative, and duty relief or preferential treatment is expressed as a lower rate rather than a negative cost component. 
   * @return insuranceCost
   */
  @javax.annotation.Nullable
  public String getInsuranceCost() {
    return insuranceCost;
  }

  public void setInsuranceCost(String insuranceCost) {
    this.insuranceCost = insuranceCost;
  }


  public CalculationRequest natureType(String natureType) {
    this.natureType = natureType;
    return this;
  }

  /**
   * Optional UPU nature type of the whole shipment (code list CL136). &#x60;31&#x60; (gift) applies the destination&#39;s gift relief, and the response&#39;s &#x60;additionalInfo&#x60; gives the reason. Any other value, or none, gives the standard calculation.  Declare a shipment the recipient paid for as a sale (for example &#x60;11&#x60;), never as a gift: gift relief is only for goods sent without payment. A gift to &#x60;US&#x60; is quoted duty only, with no state sales tax. 
   * @return natureType
   */
  @javax.annotation.Nullable
  public String getNatureType() {
    return natureType;
  }

  public void setNatureType(String natureType) {
    this.natureType = natureType;
  }


  public CalculationRequest items(List<CalculationRequestItem> items) {
    this.items = items;
    return this;
  }

  public CalculationRequest addItemsItem(CalculationRequestItem itemsItem) {
    if (this.items == null) {
      this.items = new ArrayList<>();
    }
    this.items.add(itemsItem);
    return this;
  }

  /**
   * A request is capped at 30 items.  Splitting a shipment across several calls does **not** produce the same result as one call: &#x60;shippingCost&#x60;, &#x60;handlingCost&#x60;, and &#x60;insuranceCost&#x60; are allocated pro-rata across the items *in that request*, so splitting changes every tax base and therefore the tax. If you must split a larger shipment, apportion the shipment-level costs across the calls yourself, in proportion to each call&#39;s goods value. Thresholds based on the shipment total, such as de minimis, can still give a different result. 
   * @return items
   */
  @javax.annotation.Nonnull
  public List<CalculationRequestItem> getItems() {
    return items;
  }

  public void setItems(List<CalculationRequestItem> items) {
    this.items = items;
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
   * @return the CalculationRequest instance itself
   */
  public CalculationRequest putAdditionalProperty(String key, Object value) {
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
    CalculationRequest calculationRequest = (CalculationRequest) o;
    return Objects.equals(this.destinationCountry, calculationRequest.destinationCountry) &&
        Objects.equals(this.destinationRegion, calculationRequest.destinationRegion) &&
        Objects.equals(this.shipFrom, calculationRequest.shipFrom) &&
        Objects.equals(this.currency, calculationRequest.currency) &&
        Objects.equals(this.shippingCost, calculationRequest.shippingCost) &&
        Objects.equals(this.handlingCost, calculationRequest.handlingCost) &&
        Objects.equals(this.insuranceCost, calculationRequest.insuranceCost) &&
        Objects.equals(this.natureType, calculationRequest.natureType) &&
        Objects.equals(this.items, calculationRequest.items)&&
        Objects.equals(this.additionalProperties, calculationRequest.additionalProperties);
  }

  @Override
  public int hashCode() {
    return Objects.hash(destinationCountry, destinationRegion, shipFrom, currency, shippingCost, handlingCost, insuranceCost, natureType, items, additionalProperties);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class CalculationRequest {\n");
    sb.append("    destinationCountry: ").append(toIndentedString(destinationCountry)).append("\n");
    sb.append("    destinationRegion: ").append(toIndentedString(destinationRegion)).append("\n");
    sb.append("    shipFrom: ").append(toIndentedString(shipFrom)).append("\n");
    sb.append("    currency: ").append(toIndentedString(currency)).append("\n");
    sb.append("    shippingCost: ").append(toIndentedString(shippingCost)).append("\n");
    sb.append("    handlingCost: ").append(toIndentedString(handlingCost)).append("\n");
    sb.append("    insuranceCost: ").append(toIndentedString(insuranceCost)).append("\n");
    sb.append("    natureType: ").append(toIndentedString(natureType)).append("\n");
    sb.append("    items: ").append(toIndentedString(items)).append("\n");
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
    openapiFields.add("destinationCountry");
    openapiFields.add("destinationRegion");
    openapiFields.add("shipFrom");
    openapiFields.add("currency");
    openapiFields.add("shippingCost");
    openapiFields.add("handlingCost");
    openapiFields.add("insuranceCost");
    openapiFields.add("natureType");
    openapiFields.add("items");

    // a set of required properties/fields (JSON key names)
    openapiRequiredFields = new HashSet<String>();
    openapiRequiredFields.add("destinationCountry");
    openapiRequiredFields.add("shipFrom");
    openapiRequiredFields.add("currency");
    openapiRequiredFields.add("items");
  }

  /**
   * Validates the JSON Element and throws an exception if issues found
   *
   * @param jsonElement JSON Element
   * @throws IOException if the JSON Element is invalid with respect to CalculationRequest
   */
  public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      if (jsonElement == null) {
        if (!CalculationRequest.openapiRequiredFields.isEmpty()) { // has required fields but JSON element is null
          throw new IllegalArgumentException(String.format("The required field(s) %s in CalculationRequest is not found in the empty JSON string", CalculationRequest.openapiRequiredFields.toString()));
        }
      }

      // check to make sure all required properties/fields are present in the JSON string
      for (String requiredField : CalculationRequest.openapiRequiredFields) {
        if (jsonElement.getAsJsonObject().get(requiredField) == null) {
          throw new IllegalArgumentException(String.format("The required field `%s` is not found in the JSON string: %s", requiredField, jsonElement.toString()));
        }
      }
        JsonObject jsonObj = jsonElement.getAsJsonObject();
      if (!jsonObj.get("destinationCountry").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `destinationCountry` to be a primitive type in the JSON string but got `%s`", jsonObj.get("destinationCountry").toString()));
      }
      // validate the optional field `destinationRegion`
      if (jsonObj.get("destinationRegion") != null && !jsonObj.get("destinationRegion").isJsonNull()) {
        RegionCode.validateJsonElement(jsonObj.get("destinationRegion"));
      }
      if (!jsonObj.get("shipFrom").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `shipFrom` to be a primitive type in the JSON string but got `%s`", jsonObj.get("shipFrom").toString()));
      }
      if (!jsonObj.get("currency").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `currency` to be a primitive type in the JSON string but got `%s`", jsonObj.get("currency").toString()));
      }
      if ((jsonObj.get("shippingCost") != null && !jsonObj.get("shippingCost").isJsonNull()) && !jsonObj.get("shippingCost").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `shippingCost` to be a primitive type in the JSON string but got `%s`", jsonObj.get("shippingCost").toString()));
      }
      if ((jsonObj.get("handlingCost") != null && !jsonObj.get("handlingCost").isJsonNull()) && !jsonObj.get("handlingCost").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `handlingCost` to be a primitive type in the JSON string but got `%s`", jsonObj.get("handlingCost").toString()));
      }
      if ((jsonObj.get("insuranceCost") != null && !jsonObj.get("insuranceCost").isJsonNull()) && !jsonObj.get("insuranceCost").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `insuranceCost` to be a primitive type in the JSON string but got `%s`", jsonObj.get("insuranceCost").toString()));
      }
      if ((jsonObj.get("natureType") != null && !jsonObj.get("natureType").isJsonNull()) && !jsonObj.get("natureType").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `natureType` to be a primitive type in the JSON string but got `%s`", jsonObj.get("natureType").toString()));
      }
      // ensure the required json array is present
      if (jsonObj.get("items") == null) {
        throw new IllegalArgumentException("Expected the field `linkedContent` to be an array in the JSON string but got `null`");
      } else if (!jsonObj.get("items").isJsonArray()) {
        throw new IllegalArgumentException(String.format("Expected the field `items` to be an array in the JSON string but got `%s`", jsonObj.get("items").toString()));
      }
  }

  public static class CustomTypeAdapterFactory implements TypeAdapterFactory {
    @SuppressWarnings("unchecked")
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
       if (!CalculationRequest.class.isAssignableFrom(type.getRawType())) {
         return null; // this class only serializes 'CalculationRequest' and its subtypes
       }
       final TypeAdapter<JsonElement> elementAdapter = gson.getAdapter(JsonElement.class);
       final TypeAdapter<CalculationRequest> thisAdapter
                        = gson.getDelegateAdapter(this, TypeToken.get(CalculationRequest.class));

       return (TypeAdapter<T>) new TypeAdapter<CalculationRequest>() {
           @Override
           public void write(JsonWriter out, CalculationRequest value) throws IOException {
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
           public CalculationRequest read(JsonReader in) throws IOException {
             JsonElement jsonElement = elementAdapter.read(in);
             validateJsonElement(jsonElement);
             JsonObject jsonObj = jsonElement.getAsJsonObject();
             // store additional fields in the deserialized instance
             CalculationRequest instance = thisAdapter.fromJsonTree(jsonObj);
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
   * Create an instance of CalculationRequest given an JSON string
   *
   * @param jsonString JSON string
   * @return An instance of CalculationRequest
   * @throws IOException if the JSON string is invalid with respect to CalculationRequest
   */
  public static CalculationRequest fromJson(String jsonString) throws IOException {
    return JSON.getGson().fromJson(jsonString, CalculationRequest.class);
  }

  /**
   * Convert an instance of CalculationRequest to an JSON string
   *
   * @return JSON string
   */
  public String toJson() {
    return JSON.getGson().toJson(this);
  }
}

