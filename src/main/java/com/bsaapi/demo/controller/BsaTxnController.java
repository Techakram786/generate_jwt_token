package com.bsaapi.demo.controller;
import com.bsaapi.demo.dto.RequestDto;
import com.bsaapi.demo.utils.AESUtil;
import com.bsaapi.demo.utils.JWTUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BsaTxnController {
    private final String key = "12345678901234567890123456789012"; // 32 chars = 256 bit
    private final String iv = "1234567890123456";

    @PostMapping("/encrypt-aadhaar")
    public Map<String, Object> encryptAadhaar(@RequestBody Map<String, String> requestBody) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Step 1: Get raw Aadhaar from request
            String aadhaar = requestBody.get("aadhaar");

            // Step 2: Validate input
            if (aadhaar == null || aadhaar.length() != 12) {
                response.put("status", 0);
                response.put("error", "Invalid Aadhaar number. Must be 12 digits.");
                return response;
            }

            // Step 3: Encrypt Aadhaar
            String encryptedAadhaar = AESUtil.encrypt(aadhaar, key, iv);
            response.put("status", 1);
            response.put("encryptedAadhaar", encryptedAadhaar);
        } catch (Exception e) {
            response.put("status", 0);
            response.put("error", e.getMessage());
        }
        return response;
    }

    @PostMapping("/get_beneficiery_details")
    public ResponseEntity<Map<String, Object>> fetchData(
            @RequestBody RequestDto request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {

        Map<String, Object> response = new HashMap<>();

        // todo Step 1: Check for valid Bearer token format
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.put("status", "0");
            response.put("message", "Missing or invalid Authorization header");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // todo Step 2: Extract token
        String token = authHeader.substring(7).trim();
        System.out.println("Extracted token: [" + token + "]");


        //todo  Step 3: Validate token
        if (!JWTUtil.isTokenValid(token)) {
            response.put("status", "0");
            response.put("message", "JWT token is expired or invalid");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // todo Step 4: Token is valid — proceed with business logic
        String encriptUid = request.getEncriptUid();
        String bsaTxn = request.getBsa_txn();

        if ("already_generated".equals(encriptUid)) {
            response.put("status", "3");
            response.put("message", "Digital Life Certificate has Already Generated. It is valid till 06-July-2026.");
            response.put("data", List.of(Map.of("bsa_txn", bsaTxn)));
            return ResponseEntity.ok(response);
        } else if ("not_found".equals(encriptUid)) {
            response.put("status", "2");
            response.put("message", "No Record Found");
            response.put("data", List.of(Map.of("bsa_txn", bsaTxn)));
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> data = new HashMap<>();
            data.put("applicant_name", "M BIPIN BALAGOPAL");
            data.put("ben_id", "OR-S-13063540");
            data.put("scheme_name", "INDIRA GANDHI NATIONAL OLD AGE PENSION SCHEME");
            data.put("scheme_code", "IGNOAPS");
            data.put("category_code", "GEN");
            data.put("gender", "M");
            data.put("bsa_txn", bsaTxn);
            data.put("auth_type", "ekyc");

            response.put("status", "1");
            response.put("message", "Data Retrieved Successfully");
            response.put("data", List.of(data));
            return ResponseEntity.ok(response);
        }
    }

}
