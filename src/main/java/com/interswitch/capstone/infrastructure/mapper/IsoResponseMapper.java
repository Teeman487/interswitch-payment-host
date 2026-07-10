package com.interswitch.capstone.infrastructure.mapper;

import org.springframework.stereotype.Component;

/**
 * Pure utility class — no Spring annotations needed but using @Component for injection.
 * Maps internal domain results to ISO 8583 response codes.
 */
@Component
public class IsoResponseMapper {

    /**
     * Map card status to ISO code.
     */
    public String mapCardStatusToIsoCode(String status) {
        return switch (status) {
            case "ACTIVE" -> null;  // continue
            case "INACTIVE" -> "57";
            case "BLOCKED" -> "62";
            case "LOST" -> "41";
            case "STOLEN" -> "43";
            case "EXPIRED" -> "54";
            case "CLOSED" -> "62";
            default -> "96";
        };
    }

    /**
     * Map PIN verification result to ISO code.
     */
    public String mapPinResultToIsoCode(String result, boolean cardBlocked) {
        if ("MATCH".equals(result)) {
            return null;  // continue
        } else if ("NO_MATCH".equals(result)) {
            return cardBlocked ? "75" : "55";
        }
        return "96";
    }

    /**
     * Map limit breach type to ISO code.
     */
    public String mapLimitBreachToIsoCode(String limitType) {
        return switch (limitType) {
            case "SINGLE_LIMIT" -> "61";
            case "DAILY_LIMIT" -> "61";
            case "VELOCITY_LIMIT" -> "65";
            default -> "96";
        };
    }

    /**
     * Map CBS error code to ISO code.
     */
    public String mapCbsErrorToIsoCode(String errorCode) {
        return switch (errorCode) {
            case "INSUFFICIENT_FUNDS" -> "51";
            case "ACCOUNT_NOT_ACTIVE" -> "62";
            case "ACCOUNT_NOT_FOUND" -> "14";
            default -> "96";
        };
    }

    /**
     * Get response message for ISO code.
     */
    public String getResponseMessage(String responseCode) {
        return switch (responseCode) {
            case "00" -> "Approved";
            case "14" -> "Invalid card number";
            case "41" -> "Lost card";
            case "43" -> "Stolen card";
            case "51" -> "Insufficient funds";
            case "54" -> "Expired card";
            case "55" -> "Wrong PIN";
            case "57" -> "Transaction not permitted to cardholder";
            case "61" -> "Exceeds withdrawal amount limit";
            case "62" -> "Restricted card";
            case "65" -> "Exceeds withdrawal frequency limit";
            case "75" -> "PIN tries exceeded";
            case "96" -> "System malfunction";
            default -> "Unknown error";
        };
    }
}
