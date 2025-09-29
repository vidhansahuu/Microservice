package com.MicroService.Security.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.stereotype.Service;

import java.util.Date;


@Service
public class JwtService {

    private static final String SECRET_KEY = "my-super-secret-key";
    private static final long EXPIRATION_TIME = 86400000; // 1 day

    public  String getToken(String username,String role){

        String token = JWT.create()
                .withSubject(username)
                .withClaim("role", role)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .sign(Algorithm.HMAC256(SECRET_KEY));
           return token;


    }

 /*   Symmetric key: Same secret key is used for signing and verification.

            Fast & simple: No public/private key pair needed.

    Security depends on secret: If secret leaks, anyone can generate valid tokens.
*/
    public String verifytokenToGetUsername(String token){
        String username = JWT.require(Algorithm.HMAC256(SECRET_KEY))  // IN HMAC 256 TOKEN SAME SECRET KEY IS REQUIRED TO VERIFY TOKEN..
                .build()
                .verify(token)
                .getSubject();

         return  username;

    }



}
