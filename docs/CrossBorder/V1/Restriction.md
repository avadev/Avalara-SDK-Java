

# Restriction


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**type** | [**TypeEnum**](#TypeEnum) | Direction of trade the control applies to: &#x60;import&#x60; for a control on goods entering the destination, &#x60;export&#x60; for one on goods leaving the origin. Omitted when the source does not say. Severity is not carried here — see &#x60;regulation&#x60;.  |  [optional] |
|**regulation** | [**RegulationEnum**](#RegulationEnum) | How restrictive the control is; entries are ordered by it.  - &#x60;prohibited&#x60; — the goods cannot be imported on any terms; the shipment is   blocked. - &#x60;restricted&#x60; — the goods may be imported once a condition is met: a licence,   permit, certificate, documentation, labelling, a quota, or a PGA (Partner   Government Agency) requirement. &#x60;description&#x60; says which; &#x60;authority&#x60; names   the customs authority or agency that imposes it, and &#x60;reference&#x60; links to it.  |  |
|**description** | **String** |  |  |
|**authority** | **String** | Issuing or enforcing authority. |  [optional] |
|**reference** | **URI** | Link to the authoritative source. |  [optional] |
|**recordType** | **String** | The kind of record this entry is, which decides which of the detail fields below are filled — for example a PGA determination or a UFLPA (forced-labour) risk record. Not a closed list: new values may appear. An ordinary restriction is &#x60;RESTRICTION_RULE&#x60;, or has no &#x60;recordType&#x60;; treat both the same way.  |  [optional] |
|**pgaCode** | **String** | The agency&#39;s own ACE flag code for this determination (for example &#x60;FD3&#x60;).  |  [optional] |
|**programCode2** | **String** | The agency&#39;s program code for this determination. |  [optional] |
|**programLabel1** | **String** | The agency&#39;s program name. |  [optional] |
|**programLabel2** | **String** | A secondary program name, when the agency has one. |  [optional] |
|**pgaApplicability** | **String** | Whether the agency requirement applies to this product. |  [optional] |
|**whySelected** | **String** | Why this requirement was matched to the product. |  [optional] |
|**whatCouldChange** | **String** | What could change whether the requirement applies. |  [optional] |
|**whenApply** | **String** | When the requirement applies. |  [optional] |
|**whenDoNotApply** | **String** | When the requirement does not apply. |  [optional] |
|**questionsToAsk** | **String** | Questions to answer to confirm whether the requirement applies. |  [optional] |
|**importerAction** | **String** | What the importer must do to meet the requirement. |  [optional] |
|**pgaNotes** | **String** | Additional notes on the requirement. |  [optional] |
|**riskLevel** | **String** | Risk level of the record, passed through as provided. Can appear on any &#x60;recordType&#x60;.  |  [optional] |
|**sector** | **String** | The industry sector the record applies to. |  [optional] |



## Enum: TypeEnum

| Name | Value |
|---- | -----|
| IMPORT | &quot;import&quot; |
| EXPORT | &quot;export&quot; |



## Enum: RegulationEnum

| Name | Value |
|---- | -----|
| PROHIBITED | &quot;prohibited&quot; |
| RESTRICTED | &quot;restricted&quot; |



