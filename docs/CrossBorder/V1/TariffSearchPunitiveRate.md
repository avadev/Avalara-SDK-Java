

# TariffSearchPunitiveRate


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**rate** | **TariffSearchRate** |  |  [optional] |
|**appliesUnderDeminimis** | **Boolean** |  |  [optional] |
|**hsCode99** | **String** | The Chapter 99 code for this punitive duty. |  [optional] |
|**rateLabel** | **String** |  |  [optional] |
|**description** | **String** |  |  [optional] |
|**applicability** | **String** | The duty types this punitive rate applies to. |  [optional] |
|**calculationMethod** | [**CalculationMethodEnum**](#CalculationMethodEnum) |  |  [optional] |
|**stackable** | **Boolean** | Applied on top of all other duty components. |  [optional] |
|**taxOnTax** | **Boolean** | Compounded rather than added. |  [optional] |
|**notes** | **String** | How the rate was derived, for example from &#x60;section232Parameters&#x60;. |  [optional] |
|**reliefs** | **List&lt;TariffSearchPunitiveRelief&gt;** | Exemptions or overrides evaluated for this line. Present only when one was. |  [optional] |



## Enum: CalculationMethodEnum

| Name | Value |
|---- | -----|
| ADDITIVE | &quot;ADDITIVE&quot; |
| COMPOUNDED | &quot;COMPOUNDED&quot; |
| OVERRIDE | &quot;OVERRIDE&quot; |



