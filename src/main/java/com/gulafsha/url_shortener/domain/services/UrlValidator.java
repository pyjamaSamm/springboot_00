package com.gulafsha.url_shortener.domain.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;

public class UrlValidator {
    private static final Logger log = LoggerFactory.getLogger(UrlValidator.class);

    public static boolean urlExists(String urlString)
    {
        try{
            log.debug("Checking if URL exists: {}", urlString);
            URL url = URI.create(urlString).toURL();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            int responseCode = connection.getResponseCode();
            return (responseCode >= 200 && responseCode < 400);
        }
        catch (Exception e){
            log.error("Error while checking URL: {}", urlString);
            return false;
        }
    }
}
