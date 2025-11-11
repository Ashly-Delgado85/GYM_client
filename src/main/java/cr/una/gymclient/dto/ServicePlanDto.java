package cr.una.gymclient.dto;

public class ServicePlanDto {
  public Long srvId;
  public String name;
  public String description;
  public int price;

 
  public Long getSrvId() { return srvId; }
  public String getName() { return name != null ? name : ""; }
  public String getDescription() { return description != null ? description : ""; }
  public int getPrice() { return price; }


  public void setSrvId(Long srvId) { this.srvId = srvId; }
  public void setName(String name) { this.name = name; }
  public void setDescription(String description) { this.description = description; }
  public void setPrice(int price) { this.price = price; }
}
