package com.shelfies.backend.Security;

import com.shelfies.backend.auth.TokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class JwtService {

    @Value("${application.security.jwt.secret-key}")
    private String securityKey;
    private final TokenRepository tokenRepository;


    //takes the SECURITY_KEY assumes it is encoded in base64, decodes it into bytes[] and
    // converts it into a specialized cryptographic secret key using HMAC-SHA algorithm
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(securityKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }


    //isTokenValid -> extractUsername ->extractClaim->extractAllClaims
    //----------------------------------------------------------------------------------------------------

    public boolean isTokenValid(String token, UserDetails userDetails){
        //extracts username from the token
        final String username = extractUsername(token);
        //checks if username in the token matches the username  of the UserDetails object pulled from db
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    public String extractUsername(String JwtToken){
        return extractClaim(JwtToken, Claims::getSubject);
    }

    //when request comes with a token , filter needs to read it , it calls this metho for it
    public<T> T extractClaim(String JwtToken, Function<Claims,T> claimsResolver){
        //calls extract allClaims
        final Claims claims = extractAllClaims(JwtToken);
        return claimsResolver.apply(claims);
    }

    //most important method here,
    //it takes the SecretKey, parses the token
    public Claims extractAllClaims(String JwtToken){
        return Jwts
                .parserBuilder()
                .setSigningKey(getSigningKey())
                .build()

                //the library automatically recalculates signature using the key ,
                // if signature does not match perfectly or is expired
                //it throws exceptions immediately
                //if its valid it returns Claims object
                .parseClaimsJws(JwtToken)

                .getBody();
    }

    //----------------------------------------------------------------------------------------------------


    public String generateToken(UserDetails userDetails){
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(
        Map<String, Object> extraClaims,
        UserDetails userDetails
    ){
        return Jwts
                .builder()

                //claims -> pieces of jwt data
                .setClaims(extraClaims)

                //subject -> main entity this token is about, using username here
                .setSubject(userDetails.getUsername())

                //unique id (jti) for every token. JWT dates only have second precision, so two logins
                //in the same second used to produce the SAME token string, 2 equal rows in the TOKEN
                .setId(UUID.randomUUID().toString())

                //stamping the token with the time it was made (stored in whole seconds)
                .setIssuedAt(new Date(System.currentTimeMillis()))

                //setting the expiration of token
                .setExpiration(new Date(System.currentTimeMillis() + 1000 *60*60*24))

                //locking the token using SECRET_KEY
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)

                //squashes teh whole builder configuration into the final url safe string which gets sent to the front end
                .compact();

    }

    public boolean isTokenValidInDB(String token){
        return  tokenRepository.findByToken(token)
                .map(t -> !t.isExpired() && !t.isRevoked())
                .orElse(false);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

}

//we have a separate isTokenExpired method even though extract allClaims handles it because
// allClaims throws ExpiredJwtException on token expiration before the code ever reaches !isTokenExpired(token) check

