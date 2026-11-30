

# ScreeningParty

One party to screen. A person and an organisation are separate parties, even when they share an address — a natural person and a legal entity are listed independently on sanctions and denied-party lists, and screening them as one blended record would blur both results. 

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**name** | **String** | The party&#39;s name as it should be matched. For &#x60;person&#x60;, the full name; for &#x60;org&#x60;, the registered or trading name.  |  |
|**partyType** | [**PartyTypeEnum**](#PartyTypeEnum) | Selects which list records the party is matched against. Screening an organisation as a &#x60;person&#x60;, or the reverse, degrades matching in both directions.  |  |
|**country** | **String** | ISO 3166-1 alpha-2. |  [optional] |
|**addresses** | **List&lt;ScreeningAddress&gt;** | Optional. Known addresses for this party. Supplying the same address on both a &#x60;person&#x60; and an &#x60;org&#x60; party is normal and expected — it is how a named individual at a named company is expressed.  |  [optional] |



## Enum: PartyTypeEnum

| Name | Value |
|---- | -----|
| PERSON | &quot;person&quot; |
| ORG | &quot;org&quot; |



