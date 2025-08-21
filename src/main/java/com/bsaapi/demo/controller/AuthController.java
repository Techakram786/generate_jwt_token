package com.bsaapi.demo.controller;
import com.bsaapi.demo.utils.AESUtil;
import com.bsaapi.demo.utils.JWTUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class AuthController {

    private final String key = "D3H56E89G52H5D678H95F3C5E78D9H39"; // 32 chars = 256 bit

    private final String iv = "3916547354863579"; // 16 chars = 128 bit


    @PostMapping("/encrypt")
    public Map<String, Object> generateToken() {
        Map<String, Object> response = new HashMap<>();
        try {
            String jsonData = "{\"name\":\"akram\",\"password\":\"ak@1234\"}";
            //String jsonData = "123456789";
            String encrypted = AESUtil.encrypt(jsonData, key, iv);
            System.out.println("Encrypted String: " + encrypted);
            //apDyxwSL3MbZxiiMRS99a6SimkoqI8CifU5Y+HdlulnkzjDesnaESJPuB5BuIwDg
            //String jwtToken = JWTUtil.generateToken(encrypted);

            response.put("status", 1);
            //response.put("token", jwtToken);
            response.put("encryptedValue", encrypted);
        } catch (Exception e) {
            response.put("status", 0);
            response.put("error", e.getMessage());
        }
        return response;
    }

    @PostMapping("/generate")
    public Map<String, Object> generateToken(@RequestBody Map<String, String> requestBody) {
        Map<String, Object> response = new HashMap<>();
        String name="akram";
        String password="ak@1234";
        try {
            // todo step 1 :Get encrypted string from request body
              String encrypted = requestBody.get("ec_login");

              System.out.println("Encrypted string: " + encrypted);

            // todo Step 2: Decrypt the string
              String decrypted = AESUtil.decrypt(encrypted, key, iv);

              System.out.println("Decrypted string: " + decrypted);
            // todo Step 3: Parse decrypted JSON
              ObjectMapper objectMapper = new ObjectMapper();
              Map<String, String> decryptedData = objectMapper.readValue(decrypted, new TypeReference<Map<String, String>>() {});

              String decriptedname = decryptedData.get("name");
              String decriptedpassword = decryptedData.get("password");

              System.out.println("Decrypted name: " + decriptedname);
              System.out.println("Decrypted password: " + decriptedpassword);

              if(name.equals(decriptedname) && password.equals(decriptedpassword)){
                   // todo Generate JWT using the encrypted string
                   String jwtToken = JWTUtil.generateToken(encrypted);

                   response.put("status", 1);
                   response.put("token", jwtToken);
               }
               else {

                  response.put("status", 2);
                  response.put("message", "something went wrong could not generate token.");
              }

        } catch (Exception e) {
            response.put("status", 0);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/decrypt")
    public Map<String, Object> decryptToken(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String token = body.get("token");
            String encryptedData = JWTUtil.extractEncryptedData(token);
            String decrypted = AESUtil.decrypt(encryptedData, key, iv);

            response.put("status", 1);
            response.put("data", decrypted);
        } catch (Exception e) {
            response.put("status", 0);
            response.put("error", e.getMessage());
        }
        return response;
    }
}
