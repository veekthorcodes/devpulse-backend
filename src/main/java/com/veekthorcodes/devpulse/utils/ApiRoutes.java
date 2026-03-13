package com.veekthorcodes.devpulse.utils;

public interface ApiRoutes {
  String Version = "v1";

  String BASE_URL = "/api/" + Version;

  String AUTH = BASE_URL + "/auth";

  String USERS = BASE_URL + "/users";

  String CONNECTIONS = BASE_URL + "/connections";

  String GITHUB = CONNECTIONS + "/github";

  String AZURE = CONNECTIONS + "/azure";

  String BITBUCKET = CONNECTIONS + "/bitbucket";

}
