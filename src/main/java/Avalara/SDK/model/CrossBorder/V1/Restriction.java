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
 * Restriction
 */
@javax.annotation.Generated(value = "org.openapitools.codegen.languages.JavaClientCodegen", comments = "Generator version: 7.7.0")
public class Restriction {
  /**
   * Direction of trade the control applies to: &#x60;import&#x60; for a control on goods entering the destination, &#x60;export&#x60; for one on goods leaving the origin. Omitted when the source does not say. Severity is not carried here — see &#x60;regulation&#x60;. 
   */
  @JsonAdapter(TypeEnum.Adapter.class)
  public enum TypeEnum {
    IMPORT("import"),
    
    EXPORT("export");

    private String value;

    TypeEnum(String value) {
      this.value = value;
    }

    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    public static TypeEnum fromValue(String value) {
      for (TypeEnum b : TypeEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }

    public static class Adapter extends TypeAdapter<TypeEnum> {
      @Override
      public void write(final JsonWriter jsonWriter, final TypeEnum enumeration) throws IOException {
        jsonWriter.value(enumeration.getValue());
      }

      @Override
      public TypeEnum read(final JsonReader jsonReader) throws IOException {
        String value =  jsonReader.nextString();
        return TypeEnum.fromValue(value);
      }
    }

    public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      String value = jsonElement.getAsString();
      TypeEnum.fromValue(value);
    }
  }

  public static final String SERIALIZED_NAME_TYPE = "type";
  @SerializedName(SERIALIZED_NAME_TYPE)
  private TypeEnum type;

  /**
   * How restrictive the control is; entries are ordered by it.  - &#x60;prohibited&#x60; — the goods cannot be imported on any terms; the shipment is   blocked. - &#x60;restricted&#x60; — the goods may be imported once a condition is met: a licence,   permit, certificate, documentation, labelling, a quota, or a PGA (Partner   Government Agency) requirement. &#x60;description&#x60; says which; &#x60;authority&#x60; names   the customs authority or agency that imposes it, and &#x60;reference&#x60; links to it. 
   */
  @JsonAdapter(RegulationEnum.Adapter.class)
  public enum RegulationEnum {
    PROHIBITED("prohibited"),
    
    RESTRICTED("restricted");

    private String value;

    RegulationEnum(String value) {
      this.value = value;
    }

    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    public static RegulationEnum fromValue(String value) {
      for (RegulationEnum b : RegulationEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }

    public static class Adapter extends TypeAdapter<RegulationEnum> {
      @Override
      public void write(final JsonWriter jsonWriter, final RegulationEnum enumeration) throws IOException {
        jsonWriter.value(enumeration.getValue());
      }

      @Override
      public RegulationEnum read(final JsonReader jsonReader) throws IOException {
        String value =  jsonReader.nextString();
        return RegulationEnum.fromValue(value);
      }
    }

    public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      String value = jsonElement.getAsString();
      RegulationEnum.fromValue(value);
    }
  }

  public static final String SERIALIZED_NAME_REGULATION = "regulation";
  @SerializedName(SERIALIZED_NAME_REGULATION)
  private RegulationEnum regulation;

  public static final String SERIALIZED_NAME_DESCRIPTION = "description";
  @SerializedName(SERIALIZED_NAME_DESCRIPTION)
  private String description;

  public static final String SERIALIZED_NAME_AUTHORITY = "authority";
  @SerializedName(SERIALIZED_NAME_AUTHORITY)
  private String authority;

  public static final String SERIALIZED_NAME_REFERENCE = "reference";
  @SerializedName(SERIALIZED_NAME_REFERENCE)
  private URI reference;

  public static final String SERIALIZED_NAME_RECORD_TYPE = "recordType";
  @SerializedName(SERIALIZED_NAME_RECORD_TYPE)
  private String recordType;

  public static final String SERIALIZED_NAME_PGA_CODE = "pgaCode";
  @SerializedName(SERIALIZED_NAME_PGA_CODE)
  private String pgaCode;

  public static final String SERIALIZED_NAME_PROGRAM_CODE2 = "programCode2";
  @SerializedName(SERIALIZED_NAME_PROGRAM_CODE2)
  private String programCode2;

  public static final String SERIALIZED_NAME_PROGRAM_LABEL1 = "programLabel1";
  @SerializedName(SERIALIZED_NAME_PROGRAM_LABEL1)
  private String programLabel1;

  public static final String SERIALIZED_NAME_PROGRAM_LABEL2 = "programLabel2";
  @SerializedName(SERIALIZED_NAME_PROGRAM_LABEL2)
  private String programLabel2;

  public static final String SERIALIZED_NAME_PGA_APPLICABILITY = "pgaApplicability";
  @SerializedName(SERIALIZED_NAME_PGA_APPLICABILITY)
  private String pgaApplicability;

  public static final String SERIALIZED_NAME_WHY_SELECTED = "whySelected";
  @SerializedName(SERIALIZED_NAME_WHY_SELECTED)
  private String whySelected;

  public static final String SERIALIZED_NAME_WHAT_COULD_CHANGE = "whatCouldChange";
  @SerializedName(SERIALIZED_NAME_WHAT_COULD_CHANGE)
  private String whatCouldChange;

  public static final String SERIALIZED_NAME_WHEN_APPLY = "whenApply";
  @SerializedName(SERIALIZED_NAME_WHEN_APPLY)
  private String whenApply;

  public static final String SERIALIZED_NAME_WHEN_DO_NOT_APPLY = "whenDoNotApply";
  @SerializedName(SERIALIZED_NAME_WHEN_DO_NOT_APPLY)
  private String whenDoNotApply;

  public static final String SERIALIZED_NAME_QUESTIONS_TO_ASK = "questionsToAsk";
  @SerializedName(SERIALIZED_NAME_QUESTIONS_TO_ASK)
  private String questionsToAsk;

  public static final String SERIALIZED_NAME_IMPORTER_ACTION = "importerAction";
  @SerializedName(SERIALIZED_NAME_IMPORTER_ACTION)
  private String importerAction;

  public static final String SERIALIZED_NAME_PGA_NOTES = "pgaNotes";
  @SerializedName(SERIALIZED_NAME_PGA_NOTES)
  private String pgaNotes;

  public static final String SERIALIZED_NAME_RISK_LEVEL = "riskLevel";
  @SerializedName(SERIALIZED_NAME_RISK_LEVEL)
  private String riskLevel;

  public static final String SERIALIZED_NAME_SECTOR = "sector";
  @SerializedName(SERIALIZED_NAME_SECTOR)
  private String sector;

  public Restriction() {
  }

  public Restriction type(TypeEnum type) {
    this.type = type;
    return this;
  }

  /**
   * Direction of trade the control applies to: &#x60;import&#x60; for a control on goods entering the destination, &#x60;export&#x60; for one on goods leaving the origin. Omitted when the source does not say. Severity is not carried here — see &#x60;regulation&#x60;. 
   * @return type
   */
  @javax.annotation.Nullable
  public TypeEnum getType() {
    return type;
  }

  public void setType(TypeEnum type) {
    this.type = type;
  }


  public Restriction regulation(RegulationEnum regulation) {
    this.regulation = regulation;
    return this;
  }

  /**
   * How restrictive the control is; entries are ordered by it.  - &#x60;prohibited&#x60; — the goods cannot be imported on any terms; the shipment is   blocked. - &#x60;restricted&#x60; — the goods may be imported once a condition is met: a licence,   permit, certificate, documentation, labelling, a quota, or a PGA (Partner   Government Agency) requirement. &#x60;description&#x60; says which; &#x60;authority&#x60; names   the customs authority or agency that imposes it, and &#x60;reference&#x60; links to it. 
   * @return regulation
   */
  @javax.annotation.Nonnull
  public RegulationEnum getRegulation() {
    return regulation;
  }

  public void setRegulation(RegulationEnum regulation) {
    this.regulation = regulation;
  }


  public Restriction description(String description) {
    this.description = description;
    return this;
  }

  /**
   * Get description
   * @return description
   */
  @javax.annotation.Nonnull
  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }


  public Restriction authority(String authority) {
    this.authority = authority;
    return this;
  }

  /**
   * Issuing or enforcing authority.
   * @return authority
   */
  @javax.annotation.Nullable
  public String getAuthority() {
    return authority;
  }

  public void setAuthority(String authority) {
    this.authority = authority;
  }


  public Restriction reference(URI reference) {
    this.reference = reference;
    return this;
  }

  /**
   * Link to the authoritative source.
   * @return reference
   */
  @javax.annotation.Nullable
  public URI getReference() {
    return reference;
  }

  public void setReference(URI reference) {
    this.reference = reference;
  }


  public Restriction recordType(String recordType) {
    this.recordType = recordType;
    return this;
  }

  /**
   * The kind of record this entry is, which decides which of the detail fields below are filled — for example a PGA determination or a UFLPA (forced-labour) risk record. Not a closed list: new values may appear. An ordinary restriction is &#x60;RESTRICTION_RULE&#x60;, or has no &#x60;recordType&#x60;; treat both the same way. 
   * @return recordType
   */
  @javax.annotation.Nullable
  public String getRecordType() {
    return recordType;
  }

  public void setRecordType(String recordType) {
    this.recordType = recordType;
  }


  public Restriction pgaCode(String pgaCode) {
    this.pgaCode = pgaCode;
    return this;
  }

  /**
   * The agency&#39;s own ACE flag code for this determination (for example &#x60;FD3&#x60;). 
   * @return pgaCode
   */
  @javax.annotation.Nullable
  public String getPgaCode() {
    return pgaCode;
  }

  public void setPgaCode(String pgaCode) {
    this.pgaCode = pgaCode;
  }


  public Restriction programCode2(String programCode2) {
    this.programCode2 = programCode2;
    return this;
  }

  /**
   * The agency&#39;s program code for this determination.
   * @return programCode2
   */
  @javax.annotation.Nullable
  public String getProgramCode2() {
    return programCode2;
  }

  public void setProgramCode2(String programCode2) {
    this.programCode2 = programCode2;
  }


  public Restriction programLabel1(String programLabel1) {
    this.programLabel1 = programLabel1;
    return this;
  }

  /**
   * The agency&#39;s program name.
   * @return programLabel1
   */
  @javax.annotation.Nullable
  public String getProgramLabel1() {
    return programLabel1;
  }

  public void setProgramLabel1(String programLabel1) {
    this.programLabel1 = programLabel1;
  }


  public Restriction programLabel2(String programLabel2) {
    this.programLabel2 = programLabel2;
    return this;
  }

  /**
   * A secondary program name, when the agency has one.
   * @return programLabel2
   */
  @javax.annotation.Nullable
  public String getProgramLabel2() {
    return programLabel2;
  }

  public void setProgramLabel2(String programLabel2) {
    this.programLabel2 = programLabel2;
  }


  public Restriction pgaApplicability(String pgaApplicability) {
    this.pgaApplicability = pgaApplicability;
    return this;
  }

  /**
   * Whether the agency requirement applies to this product.
   * @return pgaApplicability
   */
  @javax.annotation.Nullable
  public String getPgaApplicability() {
    return pgaApplicability;
  }

  public void setPgaApplicability(String pgaApplicability) {
    this.pgaApplicability = pgaApplicability;
  }


  public Restriction whySelected(String whySelected) {
    this.whySelected = whySelected;
    return this;
  }

  /**
   * Why this requirement was matched to the product.
   * @return whySelected
   */
  @javax.annotation.Nullable
  public String getWhySelected() {
    return whySelected;
  }

  public void setWhySelected(String whySelected) {
    this.whySelected = whySelected;
  }


  public Restriction whatCouldChange(String whatCouldChange) {
    this.whatCouldChange = whatCouldChange;
    return this;
  }

  /**
   * What could change whether the requirement applies.
   * @return whatCouldChange
   */
  @javax.annotation.Nullable
  public String getWhatCouldChange() {
    return whatCouldChange;
  }

  public void setWhatCouldChange(String whatCouldChange) {
    this.whatCouldChange = whatCouldChange;
  }


  public Restriction whenApply(String whenApply) {
    this.whenApply = whenApply;
    return this;
  }

  /**
   * When the requirement applies.
   * @return whenApply
   */
  @javax.annotation.Nullable
  public String getWhenApply() {
    return whenApply;
  }

  public void setWhenApply(String whenApply) {
    this.whenApply = whenApply;
  }


  public Restriction whenDoNotApply(String whenDoNotApply) {
    this.whenDoNotApply = whenDoNotApply;
    return this;
  }

  /**
   * When the requirement does not apply.
   * @return whenDoNotApply
   */
  @javax.annotation.Nullable
  public String getWhenDoNotApply() {
    return whenDoNotApply;
  }

  public void setWhenDoNotApply(String whenDoNotApply) {
    this.whenDoNotApply = whenDoNotApply;
  }


  public Restriction questionsToAsk(String questionsToAsk) {
    this.questionsToAsk = questionsToAsk;
    return this;
  }

  /**
   * Questions to answer to confirm whether the requirement applies.
   * @return questionsToAsk
   */
  @javax.annotation.Nullable
  public String getQuestionsToAsk() {
    return questionsToAsk;
  }

  public void setQuestionsToAsk(String questionsToAsk) {
    this.questionsToAsk = questionsToAsk;
  }


  public Restriction importerAction(String importerAction) {
    this.importerAction = importerAction;
    return this;
  }

  /**
   * What the importer must do to meet the requirement.
   * @return importerAction
   */
  @javax.annotation.Nullable
  public String getImporterAction() {
    return importerAction;
  }

  public void setImporterAction(String importerAction) {
    this.importerAction = importerAction;
  }


  public Restriction pgaNotes(String pgaNotes) {
    this.pgaNotes = pgaNotes;
    return this;
  }

  /**
   * Additional notes on the requirement.
   * @return pgaNotes
   */
  @javax.annotation.Nullable
  public String getPgaNotes() {
    return pgaNotes;
  }

  public void setPgaNotes(String pgaNotes) {
    this.pgaNotes = pgaNotes;
  }


  public Restriction riskLevel(String riskLevel) {
    this.riskLevel = riskLevel;
    return this;
  }

  /**
   * Risk level of the record, passed through as provided. Can appear on any &#x60;recordType&#x60;. 
   * @return riskLevel
   */
  @javax.annotation.Nullable
  public String getRiskLevel() {
    return riskLevel;
  }

  public void setRiskLevel(String riskLevel) {
    this.riskLevel = riskLevel;
  }


  public Restriction sector(String sector) {
    this.sector = sector;
    return this;
  }

  /**
   * The industry sector the record applies to.
   * @return sector
   */
  @javax.annotation.Nullable
  public String getSector() {
    return sector;
  }

  public void setSector(String sector) {
    this.sector = sector;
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
   * @return the Restriction instance itself
   */
  public Restriction putAdditionalProperty(String key, Object value) {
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
    Restriction restriction = (Restriction) o;
    return Objects.equals(this.type, restriction.type) &&
        Objects.equals(this.regulation, restriction.regulation) &&
        Objects.equals(this.description, restriction.description) &&
        Objects.equals(this.authority, restriction.authority) &&
        Objects.equals(this.reference, restriction.reference) &&
        Objects.equals(this.recordType, restriction.recordType) &&
        Objects.equals(this.pgaCode, restriction.pgaCode) &&
        Objects.equals(this.programCode2, restriction.programCode2) &&
        Objects.equals(this.programLabel1, restriction.programLabel1) &&
        Objects.equals(this.programLabel2, restriction.programLabel2) &&
        Objects.equals(this.pgaApplicability, restriction.pgaApplicability) &&
        Objects.equals(this.whySelected, restriction.whySelected) &&
        Objects.equals(this.whatCouldChange, restriction.whatCouldChange) &&
        Objects.equals(this.whenApply, restriction.whenApply) &&
        Objects.equals(this.whenDoNotApply, restriction.whenDoNotApply) &&
        Objects.equals(this.questionsToAsk, restriction.questionsToAsk) &&
        Objects.equals(this.importerAction, restriction.importerAction) &&
        Objects.equals(this.pgaNotes, restriction.pgaNotes) &&
        Objects.equals(this.riskLevel, restriction.riskLevel) &&
        Objects.equals(this.sector, restriction.sector)&&
        Objects.equals(this.additionalProperties, restriction.additionalProperties);
  }

  @Override
  public int hashCode() {
    return Objects.hash(type, regulation, description, authority, reference, recordType, pgaCode, programCode2, programLabel1, programLabel2, pgaApplicability, whySelected, whatCouldChange, whenApply, whenDoNotApply, questionsToAsk, importerAction, pgaNotes, riskLevel, sector, additionalProperties);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class Restriction {\n");
    sb.append("    type: ").append(toIndentedString(type)).append("\n");
    sb.append("    regulation: ").append(toIndentedString(regulation)).append("\n");
    sb.append("    description: ").append(toIndentedString(description)).append("\n");
    sb.append("    authority: ").append(toIndentedString(authority)).append("\n");
    sb.append("    reference: ").append(toIndentedString(reference)).append("\n");
    sb.append("    recordType: ").append(toIndentedString(recordType)).append("\n");
    sb.append("    pgaCode: ").append(toIndentedString(pgaCode)).append("\n");
    sb.append("    programCode2: ").append(toIndentedString(programCode2)).append("\n");
    sb.append("    programLabel1: ").append(toIndentedString(programLabel1)).append("\n");
    sb.append("    programLabel2: ").append(toIndentedString(programLabel2)).append("\n");
    sb.append("    pgaApplicability: ").append(toIndentedString(pgaApplicability)).append("\n");
    sb.append("    whySelected: ").append(toIndentedString(whySelected)).append("\n");
    sb.append("    whatCouldChange: ").append(toIndentedString(whatCouldChange)).append("\n");
    sb.append("    whenApply: ").append(toIndentedString(whenApply)).append("\n");
    sb.append("    whenDoNotApply: ").append(toIndentedString(whenDoNotApply)).append("\n");
    sb.append("    questionsToAsk: ").append(toIndentedString(questionsToAsk)).append("\n");
    sb.append("    importerAction: ").append(toIndentedString(importerAction)).append("\n");
    sb.append("    pgaNotes: ").append(toIndentedString(pgaNotes)).append("\n");
    sb.append("    riskLevel: ").append(toIndentedString(riskLevel)).append("\n");
    sb.append("    sector: ").append(toIndentedString(sector)).append("\n");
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
    openapiFields.add("description");
    openapiFields.add("authority");
    openapiFields.add("reference");
    openapiFields.add("recordType");
    openapiFields.add("pgaCode");
    openapiFields.add("programCode2");
    openapiFields.add("programLabel1");
    openapiFields.add("programLabel2");
    openapiFields.add("pgaApplicability");
    openapiFields.add("whySelected");
    openapiFields.add("whatCouldChange");
    openapiFields.add("whenApply");
    openapiFields.add("whenDoNotApply");
    openapiFields.add("questionsToAsk");
    openapiFields.add("importerAction");
    openapiFields.add("pgaNotes");
    openapiFields.add("riskLevel");
    openapiFields.add("sector");

    // a set of required properties/fields (JSON key names)
    openapiRequiredFields = new HashSet<String>();
    openapiRequiredFields.add("regulation");
    openapiRequiredFields.add("description");
  }

  /**
   * Validates the JSON Element and throws an exception if issues found
   *
   * @param jsonElement JSON Element
   * @throws IOException if the JSON Element is invalid with respect to Restriction
   */
  public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      if (jsonElement == null) {
        if (!Restriction.openapiRequiredFields.isEmpty()) { // has required fields but JSON element is null
          throw new IllegalArgumentException(String.format("The required field(s) %s in Restriction is not found in the empty JSON string", Restriction.openapiRequiredFields.toString()));
        }
      }

      // check to make sure all required properties/fields are present in the JSON string
      for (String requiredField : Restriction.openapiRequiredFields) {
        if (jsonElement.getAsJsonObject().get(requiredField) == null) {
          throw new IllegalArgumentException(String.format("The required field `%s` is not found in the JSON string: %s", requiredField, jsonElement.toString()));
        }
      }
        JsonObject jsonObj = jsonElement.getAsJsonObject();
      if ((jsonObj.get("type") != null && !jsonObj.get("type").isJsonNull()) && !jsonObj.get("type").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `type` to be a primitive type in the JSON string but got `%s`", jsonObj.get("type").toString()));
      }
      // validate the optional field `type`
      if (jsonObj.get("type") != null && !jsonObj.get("type").isJsonNull()) {
        TypeEnum.validateJsonElement(jsonObj.get("type"));
      }
      if (!jsonObj.get("regulation").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `regulation` to be a primitive type in the JSON string but got `%s`", jsonObj.get("regulation").toString()));
      }
      // validate the required field `regulation`
      RegulationEnum.validateJsonElement(jsonObj.get("regulation"));
      if (!jsonObj.get("description").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `description` to be a primitive type in the JSON string but got `%s`", jsonObj.get("description").toString()));
      }
      if ((jsonObj.get("authority") != null && !jsonObj.get("authority").isJsonNull()) && !jsonObj.get("authority").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `authority` to be a primitive type in the JSON string but got `%s`", jsonObj.get("authority").toString()));
      }
      if ((jsonObj.get("reference") != null && !jsonObj.get("reference").isJsonNull()) && !jsonObj.get("reference").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `reference` to be a primitive type in the JSON string but got `%s`", jsonObj.get("reference").toString()));
      }
      if ((jsonObj.get("recordType") != null && !jsonObj.get("recordType").isJsonNull()) && !jsonObj.get("recordType").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `recordType` to be a primitive type in the JSON string but got `%s`", jsonObj.get("recordType").toString()));
      }
      if ((jsonObj.get("pgaCode") != null && !jsonObj.get("pgaCode").isJsonNull()) && !jsonObj.get("pgaCode").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `pgaCode` to be a primitive type in the JSON string but got `%s`", jsonObj.get("pgaCode").toString()));
      }
      if ((jsonObj.get("programCode2") != null && !jsonObj.get("programCode2").isJsonNull()) && !jsonObj.get("programCode2").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `programCode2` to be a primitive type in the JSON string but got `%s`", jsonObj.get("programCode2").toString()));
      }
      if ((jsonObj.get("programLabel1") != null && !jsonObj.get("programLabel1").isJsonNull()) && !jsonObj.get("programLabel1").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `programLabel1` to be a primitive type in the JSON string but got `%s`", jsonObj.get("programLabel1").toString()));
      }
      if ((jsonObj.get("programLabel2") != null && !jsonObj.get("programLabel2").isJsonNull()) && !jsonObj.get("programLabel2").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `programLabel2` to be a primitive type in the JSON string but got `%s`", jsonObj.get("programLabel2").toString()));
      }
      if ((jsonObj.get("pgaApplicability") != null && !jsonObj.get("pgaApplicability").isJsonNull()) && !jsonObj.get("pgaApplicability").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `pgaApplicability` to be a primitive type in the JSON string but got `%s`", jsonObj.get("pgaApplicability").toString()));
      }
      if ((jsonObj.get("whySelected") != null && !jsonObj.get("whySelected").isJsonNull()) && !jsonObj.get("whySelected").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `whySelected` to be a primitive type in the JSON string but got `%s`", jsonObj.get("whySelected").toString()));
      }
      if ((jsonObj.get("whatCouldChange") != null && !jsonObj.get("whatCouldChange").isJsonNull()) && !jsonObj.get("whatCouldChange").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `whatCouldChange` to be a primitive type in the JSON string but got `%s`", jsonObj.get("whatCouldChange").toString()));
      }
      if ((jsonObj.get("whenApply") != null && !jsonObj.get("whenApply").isJsonNull()) && !jsonObj.get("whenApply").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `whenApply` to be a primitive type in the JSON string but got `%s`", jsonObj.get("whenApply").toString()));
      }
      if ((jsonObj.get("whenDoNotApply") != null && !jsonObj.get("whenDoNotApply").isJsonNull()) && !jsonObj.get("whenDoNotApply").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `whenDoNotApply` to be a primitive type in the JSON string but got `%s`", jsonObj.get("whenDoNotApply").toString()));
      }
      if ((jsonObj.get("questionsToAsk") != null && !jsonObj.get("questionsToAsk").isJsonNull()) && !jsonObj.get("questionsToAsk").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `questionsToAsk` to be a primitive type in the JSON string but got `%s`", jsonObj.get("questionsToAsk").toString()));
      }
      if ((jsonObj.get("importerAction") != null && !jsonObj.get("importerAction").isJsonNull()) && !jsonObj.get("importerAction").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `importerAction` to be a primitive type in the JSON string but got `%s`", jsonObj.get("importerAction").toString()));
      }
      if ((jsonObj.get("pgaNotes") != null && !jsonObj.get("pgaNotes").isJsonNull()) && !jsonObj.get("pgaNotes").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `pgaNotes` to be a primitive type in the JSON string but got `%s`", jsonObj.get("pgaNotes").toString()));
      }
      if ((jsonObj.get("riskLevel") != null && !jsonObj.get("riskLevel").isJsonNull()) && !jsonObj.get("riskLevel").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `riskLevel` to be a primitive type in the JSON string but got `%s`", jsonObj.get("riskLevel").toString()));
      }
      if ((jsonObj.get("sector") != null && !jsonObj.get("sector").isJsonNull()) && !jsonObj.get("sector").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `sector` to be a primitive type in the JSON string but got `%s`", jsonObj.get("sector").toString()));
      }
  }

  public static class CustomTypeAdapterFactory implements TypeAdapterFactory {
    @SuppressWarnings("unchecked")
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
       if (!Restriction.class.isAssignableFrom(type.getRawType())) {
         return null; // this class only serializes 'Restriction' and its subtypes
       }
       final TypeAdapter<JsonElement> elementAdapter = gson.getAdapter(JsonElement.class);
       final TypeAdapter<Restriction> thisAdapter
                        = gson.getDelegateAdapter(this, TypeToken.get(Restriction.class));

       return (TypeAdapter<T>) new TypeAdapter<Restriction>() {
           @Override
           public void write(JsonWriter out, Restriction value) throws IOException {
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
           public Restriction read(JsonReader in) throws IOException {
             JsonElement jsonElement = elementAdapter.read(in);
             validateJsonElement(jsonElement);
             JsonObject jsonObj = jsonElement.getAsJsonObject();
             // store additional fields in the deserialized instance
             Restriction instance = thisAdapter.fromJsonTree(jsonObj);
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
   * Create an instance of Restriction given an JSON string
   *
   * @param jsonString JSON string
   * @return An instance of Restriction
   * @throws IOException if the JSON string is invalid with respect to Restriction
   */
  public static Restriction fromJson(String jsonString) throws IOException {
    return JSON.getGson().fromJson(jsonString, Restriction.class);
  }

  /**
   * Convert an instance of Restriction to an JSON string
   *
   * @return JSON string
   */
  public String toJson() {
    return JSON.getGson().toJson(this);
  }
}

