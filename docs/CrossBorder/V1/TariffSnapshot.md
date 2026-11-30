

# TariffSnapshot

One dated tariff snapshot for the product, returned whole; the response is an array of these in date order, starting at the window's first date. The request fields are echoed; everything else is as of `effectiveDate`.  `cvds` and `adds` are present only when `hasCVD` and `hasADD` are `true`. 

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**shipFrom** | **String** |  |  [optional] |
|**destinationCountry** | **String** |  |  [optional] |
|**countryOfOrigin** | **String** |  |  [optional] |
|**hsCode** | **String** | The code the snapshot was computed for, with any separators removed. |  [optional] |
|**title** | **String** |  |  [optional] |
|**manufacturerName** | **String** |  |  [optional] |
|**shipmentType** | [**ShipmentTypeEnum**](#ShipmentTypeEnum) |  |  [optional] |
|**effectiveDate** | **LocalDate** | The effective date this snapshot describes. |  [optional] |
|**effectiveRate** | **String** | Total ad valorem duty as a decimal-fraction string (&#x60;\&quot;0.15\&quot;&#x60; is 15%): MFN, punitive and, where they apply, CVD/ADD. With &#x60;preferenceProgramApplicable&#x60;, it is only the selected FTA rate. With &#x60;postal&#x60;, it is only the punitive rates. Absent when a per-unit duty applies, since no single percentage then describes the duty.  |  [optional] |
|**effectiveRateFormula** | **String** | How &#x60;effectiveRate&#x60; was assembled from the components below. |  [optional] |
|**duty** | **TariffSearchDuty** |  |  [optional] |
|**hasRestrictions** | **Boolean** |  |  [optional] |
|**hasPGA** | **Boolean** | Whether a partner government agency requirement applies at the destination. |  [optional] |
|**restrictions** | **List&lt;TariffSearchRestriction&gt;** |  |  [optional] |
|**hasCVD** | **Boolean** |  |  [optional] |
|**cvds** | **List&lt;TariffSearchCvdAdd&gt;** | Countervailing duty orders that cover the product. |  [optional] |
|**hasADD** | **Boolean** |  |  [optional] |
|**adds** | **List&lt;TariffSearchCvdAdd&gt;** | Anti-dumping duty orders that cover the product. |  [optional] |



## Enum: ShipmentTypeEnum

| Name | Value |
|---- | -----|
| POSTAL | &quot;postal&quot; |
| COURIER | &quot;courier&quot; |



