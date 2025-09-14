package com.aarronevans.heliosx.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Response returned to show whether a customer is eligible for the medication or not. If they're not, it returns a list
 * of reasons why they're not suitable for the medication, which can be displayed to them via the UI
 */
@AllArgsConstructor
@Getter
@Setter
public class EligibilityResponse
{
    // JsonProperty so that the field is properly serialised in JSON responses
    @JsonProperty("isEligible")
    private boolean isEligible;
    private List<String> disqualifyingReasons;
}
