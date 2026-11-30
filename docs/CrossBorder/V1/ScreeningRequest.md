

# ScreeningRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**parties** | **List&lt;ScreeningParty&gt;** | One or more parties to screen in a single call. Each is screened independently and gets its own entry in &#x60;results&#x60;, in the same order.  Capped at 5: a shipment typically involves a handful of named parties, not a batch. Note that the roll-up &#x60;decision&#x60; covers only the parties in this request, so a caller splitting a longer list across calls must combine the severities themselves.  |  |
|**maxMatches** | **Integer** | Maximum matches returned per party. Ranked by &#x60;confidenceScore&#x60;, highest first, so a lower value truncates the weakest matches rather than sampling arbitrarily.  |  [optional] |



