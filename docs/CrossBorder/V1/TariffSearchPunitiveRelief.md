

# TariffSearchPunitiveRelief


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**rate** | **TariffSearchRate** |  |  [optional] |
|**hsCode99** | **String** |  |  [optional] |
|**reliefEffect** | [**ReliefEffectEnum**](#ReliefEffectEnum) |  |  [optional] |
|**applicabilitySummary** | **String** |  |  [optional] |
|**requiredParameter** | **List&lt;String&gt;** | The &#x60;exemptions&#x60; claims this relief needs. |  [optional] |
|**status** | [**StatusEnum**](#StatusEnum) |  |  [optional] |



## Enum: ReliefEffectEnum

| Name | Value |
|---- | -----|
| EXEMPTION | &quot;EXEMPTION&quot; |
| RATE_OVERRIDE | &quot;RATE_OVERRIDE&quot; |
| OVERRIDE | &quot;OVERRIDE&quot; |



## Enum: StatusEnum

| Name | Value |
|---- | -----|
| APPLIED | &quot;APPLIED&quot; |
| NOT_APPLIED | &quot;NOT_APPLIED&quot; |



