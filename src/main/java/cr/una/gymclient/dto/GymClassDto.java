package cr.una.gymclient.dto;


public class GymClassDto {
  public Long clsId;
  public ServicePlanDto service;
  public TrainerDto trainer;
  public String room;
  public int capacity;
  public String startTime; 
  public String endTime;  
  public transient int available = -1;

 
  public Long getClsId() { return clsId; }
  public ServicePlanDto getService() { return service; }
  public TrainerDto getTrainer() { return trainer; }
  public String getRoom() { return room; }
  public int getCapacity() { return capacity; }
  public String getStartTime() { return startTime; }
  public String getEndTime() { return endTime; }
  public int getAvailable() { return available; }

  
  public void setClsId(Long clsId) { this.clsId = clsId; }
  public void setService(ServicePlanDto service) { this.service = service; }
  public void setTrainer(TrainerDto trainer) { this.trainer = trainer; }
  public void setRoom(String room) { this.room = room; }
  public void setCapacity(int capacity) { this.capacity = capacity; }
  public void setStartTime(String startTime) { this.startTime = startTime; }
  public void setEndTime(String endTime) { this.endTime = endTime; }
  public void setAvailable(int available) { this.available = available; }

  
  public String getServiceName() { return (service != null ? service.getName() : ""); }
  public String getTrainerName() { return (trainer != null ? trainer.getFullName() : ""); }
  public String getRoomName()    { return room != null ? room : ""; }

  
  public String getStart() { return startTime != null ? startTime : ""; }
  public String getEnd()   { return endTime   != null ? endTime   : ""; }
}
