package cr.una.gymclient.dto;

public class TrainerDto {
  public Long trainerId;
  public String fullName;
  public String specialty;
  public String email;

 
  public Long getTrainerId() { return trainerId; }
  public String getFullName() { return fullName != null ? fullName : ""; }
 
  public String getName() { return getFullName(); }
  public String getSpecialty() { return specialty != null ? specialty : ""; }
  public String getEmail() { return email != null ? email : ""; }

 
  public void setTrainerId(Long trainerId) { this.trainerId = trainerId; }
  public void setFullName(String fullName) { this.fullName = fullName; }
  public void setSpecialty(String specialty) { this.specialty = specialty; }
  public void setEmail(String email) { this.email = email; }
}
