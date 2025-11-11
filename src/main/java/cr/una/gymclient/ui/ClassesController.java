package cr.una.gymclient.ui;

import cr.una.gymclient.dto.GymClassDto;
import cr.una.gymclient.net.ApiClient;
import cr.una.gymclient.net.RealtimeClient;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

import java.util.List;
import java.util.concurrent.Callable;

public class ClassesController {

  @FXML private TableView<GymClassDto> table;
  @FXML private TableColumn<GymClassDto, Long>    colId;
  @FXML private TableColumn<GymClassDto, String>  colService;
  @FXML private TableColumn<GymClassDto, String>  colTrainer;
  @FXML private TableColumn<GymClassDto, String>  colRoom;
  @FXML private TableColumn<GymClassDto, Integer> colCapacity;
  @FXML private TableColumn<GymClassDto, Integer> colAvail;
  @FXML private TableColumn<GymClassDto, String>  colStart;
  @FXML private TableColumn<GymClassDto, String>  colEnd;
  @FXML private TableColumn<GymClassDto, Void>    colActions;
  @FXML private Label status;

  private final ApiClient api = new ApiClient();

  @FXML
  public void initialize() {
   
    colId.setCellValueFactory(new PropertyValueFactory<>("clsId"));
    colService.setCellValueFactory(new PropertyValueFactory<>("serviceName"));
    colTrainer.setCellValueFactory(new PropertyValueFactory<>("trainerName"));
    colRoom.setCellValueFactory(new PropertyValueFactory<>("roomName"));
    colCapacity.setCellValueFactory(new PropertyValueFactory<>("capacity"));
    colAvail.setCellValueFactory(new PropertyValueFactory<>("available"));
    colStart.setCellValueFactory(new PropertyValueFactory<>("start"));
    colEnd.setCellValueFactory(new PropertyValueFactory<>("end"));

    addActionsColumn();
    onRefresh();
  }

 

  @FXML
  public void onRefresh() {
    runBg(() -> {
      List<GymClassDto> list = api.getClasses(); 
      Platform.runLater(() -> {
        table.getItems().setAll(list);
        status.setText("Clases cargadas: " + list.size() + " — consultando disponibles...");
      });

     
      for (GymClassDto gc : list) {
        Long id = gc.getClsId();
        if (id == null) continue;
        try {
          int n = api.getAvailable(id); 
          gc.setAvailable(n);
          Platform.runLater(table::refresh);
        } catch (Exception ignored) {
         
        }
      }
      return null;
    }, ex -> showError("Error cargando clases: " + ex.getMessage()));
  }

  @FXML
  public void onAvailRest() {
    Long id = selectedId();
    if (id == null) return;

    GymClassDto sel = table.getSelectionModel().getSelectedItem();

    runBg(() -> {
      int n = api.getAvailable(id);
      Platform.runLater(() -> {
        showInfo("Disponibles (REST): " + n);
        if (sel != null) { sel.setAvailable(n); table.refresh(); }
      });
      return null;
    }, ex -> showError("REST error: " + ex.getMessage()));
  }

  @FXML
  public void onAvailSocket() {
    Long id = selectedId();
    if (id == null) return;

    GymClassDto sel = table.getSelectionModel().getSelectedItem();

    runBg(() -> {
      String resp = RealtimeClient.queryAvail(id); 
      int n = parseOkInt(resp);
      Platform.runLater(() -> {
        showInfo("Tiempo real (socket): " + resp);
        if (sel != null && n >= 0) { sel.setAvailable(n); table.refresh(); }
      });
      return null;
    }, ex -> showError("Socket error: " + ex.getMessage()));
  }



  private void addActionsColumn() {
    Callback<TableColumn<GymClassDto, Void>, TableCell<GymClassDto, Void>> factory = col -> new TableCell<>() {
      private final Button btn = new Button("Reservar");
      {
        btn.setOnAction(ev -> {
          GymClassDto row = getTableView().getItems().get(getIndex());
          Long clsId = row.getClsId();
          if (clsId == null) { showWarn("ID de clase inválido."); return; }

          runBg(() -> {
            api.createReservation(1L, clsId, 1); 
            Platform.runLater(() -> { showInfo("Reserva creada para clase " + clsId); onRefresh(); });
            return null;
          }, ex -> showError("No se pudo reservar: " + ex.getMessage()));
        });
      }
      @Override protected void updateItem(Void item, boolean empty) {
        super.updateItem(item, empty);
        setGraphic(empty ? null : btn);
      }
    };
    colActions.setCellFactory(factory);
  }

 

  private Long selectedId() {
    GymClassDto sel = table.getSelectionModel().getSelectedItem();
    if (sel == null) { showWarn("Selecciona una clase primero."); return null; }
    return sel.getClsId();
  }

  private int parseOkInt(String resp) {
    if (resp == null) return -1;
    String[] p = resp.trim().split("\\s+");
    if (p.length >= 2 && "OK".equalsIgnoreCase(p[0])) {
      try { return Integer.parseInt(p[1]); } catch (NumberFormatException ignored) {}
    }
    return -1;
  }

  
  private void runBg(Callable<?> ioTask, java.util.function.Consumer<Exception> onError){
    Thread t = new Thread(() -> {
      try { ioTask.call(); }
      catch (Exception ex) { Platform.runLater(() -> onError.accept(ex)); }
    }, "ui-bg");
    t.setDaemon(true); t.start();
  }

  private void showInfo(String msg){ status.setText(msg); new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); }
  private void showWarn(String msg){ status.setText(msg); new Alert(Alert.AlertType.WARNING, msg).showAndWait(); }
  private void showError(String msg){ status.setText(msg); new Alert(Alert.AlertType.ERROR, msg).showAndWait(); }
}
