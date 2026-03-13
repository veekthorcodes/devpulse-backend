package com.veekthorcodes.devpulse.connections.common;

public enum Provider {
  GITHUB,
  AZURE_DEVOPS,
  BITBUCKET;

  public String getDisplayName() {
    return switch (this) {
      case GITHUB -> "GitHub";
      case AZURE_DEVOPS -> "Azure DevOps";
      case BITBUCKET -> "Bitbucket";
    };
  }
}
