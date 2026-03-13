package com.veekthorcodes.devpulse.connections.azure;

import com.veekthorcodes.devpulse.connections.common.BaseConnection;
import com.veekthorcodes.devpulse.connections.common.Provider;
import com.veekthorcodes.devpulse.users.User;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@DiscriminatorValue("AZURE_DEVOPS")
@Table(name = "azure_connections")
public class AzureConnection extends BaseConnection {

  @Column(name = "organization", nullable = false)
  private String organization;

  @Column(name = "project")
  private String project;

  @Column(name = "all_projects")
  private Boolean allProjects = false;

  @Column(name = "repositories", columnDefinition = "jsonb")
  private List<String> repositories;

  @Column(name = "instance")
  private String instance;

  protected AzureConnection() {
  }

  public AzureConnection(User user, String accessToken, String email,
      String organization, String project, Boolean allProjects) {
    super(user, accessToken, email);
    this.organization = organization;
    this.project = project;
    this.allProjects = allProjects != null ? allProjects : false;
  }

  @Override
  public Provider getProvider() {
    return Provider.AZURE_DEVOPS;
  }

  // Getters and setters
  public String getOrganization() {
    return organization;
  }

  public void setOrganization(String organization) {
    this.organization = organization;
  }

  public String getProject() {
    return project;
  }

  public void setProject(String project) {
    this.project = project;
  }

  public Boolean getAllProjects() {
    return allProjects;
  }

  public void setAllProjects(Boolean allProjects) {
    this.allProjects = allProjects;
  }

  public List<String> getRepositories() {
    return repositories;
  }

  public void setRepositories(List<String> repositories) {
    this.repositories = repositories;
  }

  public String getInstance() {
    return instance;
  }

  public void setInstance(String instance) {
    this.instance = instance;
  }
}
