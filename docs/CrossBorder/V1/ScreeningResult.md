

# ScreeningResult


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**decision** | **ScreeningDecision** |  |  |
|**inputParty** | **ScreeningParty** | The submitted party, echoed. With multiple parties in one request this is what ties a result back to its input, and it is what a caller should retain as the record of what was screened.  |  |
|**matches** | **List&lt;ScreeningMatch&gt;** | Matches for this party, ranked by &#x60;confidenceScore&#x60; descending. Empty when the decision is &#x60;clear&#x60;, including a &#x60;clear&#x60; a reviewer reached by overriding a &#x60;review&#x60; or &#x60;block&#x60;. The screening provider also scores weaker candidates for every party; on a &#x60;clear&#x60; they are not matches and are not returned.  |  |



