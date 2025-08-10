/*
 * Sistemas de Telecomunicacoes 
 *          2022/2023
 */
package protocol;

import terminal.Simulator;
import simulator.Frame;
import simulator.AckFrameIF;
import simulator.DataFrameIF;
import simulator.NakFrameIF;
import terminal.NetworkLayer;
import terminal.Terminal;

import java.util.Arrays;

/**
 * Protocol 4 : Go-back-N protocol
 *
 * @author 63368
 */
public class GoBackN extends Base_Protocol implements Callbacks {

  public GoBackN(Simulator _sim, NetworkLayer _net) {
    super(_sim, _net); // Calls the constructor of Base_Protocol
    next_frame_to_send = 0;

  }

  /**
   * Fetches the network layer for the next packet and starts it transmission
   * @return true is started data frame transmission, false otherwise
   */
  private void send_next_data_packet() {
    sending_buffer = net.from_network_layer();
    if (sending_buffer != null) {
      Frame frame = Frame.new_Data_Frame(next_frame_to_send /*seq*/ ,
        prev_seq(0) /* ack= the one before 0 */ ,
        net.get_recvbuffsize() /* returns the buffer space available in the network layer */ ,
        sending_buffer);
      sim.to_physical_layer(frame, false /* do not interrupt an ongoing transmission*/ ); //mandar a sena
      sim.start_data_timer(next_frame_to_send);

      buffer[bufferSize] = String.valueOf(next_frame_to_send); //converte para uma string como pedido pelo professor
      bufferSize += 1;

      next_frame_to_send = next_seq(next_frame_to_send);
    }
  }

  /**
   * CALLBACK FUNCTION: handle the beginning of the simulation event
   *
   * @param time current simulation time
   */
  @Override
  public void start_simulation(long time) {
    sim.Log("\nGo-Back-N Protocol\n\n");
    send_next_data_packet();
  }

  /**
   * CALLBACK FUNCTION: handle the end of Data frame transmission, start timer
   * and send next until reaching the end of the sending window.
   *
   * @param time current simulation time
   * @param seq sequence number of the Data frame transmitted
   */
  @Override
  public void handle_Data_end(long time, int seq) {
    String bufferInfo = "\n\nTamanho do buffer: " + String.valueOf(bufferSize) + "\n\n";
    sim.Log(bufferInfo);

  } //mudar aqui e no emissor

  /**
   * CALLBACK FUNCTION: handle the timer event; retransmit failed frames.
   *
   * @param time current simulation time
   * @param key  timer key (sequence number)
   */
  @Override
  public void handle_Data_Timer(long time, int key) {
    sim.Log(time + " Data Timeout\n");
    send_next_data_packet();

  }

  /**
   * CALLBACK FUNCTION: handle the ack timer event; send ACK frame
   *
   * @param time current simulation time
   */
  @Override
  public void handle_ack_Timer(long time) {
    if (Terminal.debug) {
      sim.Log(time + "Ack_timeout\n");
    }

    //last_frame_sended = frame;
    Arrays.fill(buffer, 0);
    bufferSize = 0;

    new_ack_frame = Frame.new_Ack_Frame(prev_seq(frame_expected), net.get_recvbuffsize());
    sim.to_physical_layer(new_ack_frame, true);
  }

  /**
   * CALLBACK FUNCTION: handle the reception of a frame from the physical
   * layer
   *
   * @param time current simulation time
   * @param frame frame received
   */
  @Override
  public void from_physical_layer(long time, Frame frame) {
    //Sender
    if (frame.kind() == Frame.ACK_FRAME) { // checks the frame kind
      if (frame.ack() == prev_seq(next_frame_to_send)) { // check the sequence number
        sim.cancel_data_timer(prev_seq(next_frame_to_send));
        if (net.has_more_packets_to_send()) { //verificar se ha mais pacotes a enviar

          send_next_data_packet(); //envia o proximo pacote
          //Ao receber o ACK, o buffer esvazia

        }
      }

      //Receiver
      if (frame.kind() == Frame.ACK_FRAME) { // checks the frame kind
        if (frame.seq() == frame_expected) { //If it is the expected frame
          if (net.to_network_layer(frame.info())) {

            frame_expected = next_seq(frame_expected);
          }
        }
      }
    }
  }

  /**
   * CALLBACK FUNCTION: handle the end of the simulation
   *
   * @param time current simulation time
   */
  @Override
  public void end_simulation(long time) {
    sim.Log("Stopping simulation\n");
  }

  /* Variables */
  /**
   * Reference to the simulator (Terminal), to get the configuration and send
   * commands
   */
  //final Simulator sim;  -  Inherited from Base_Protocol
  /**
   * Reference to the network layer, to send a receive packets
   */
  //final NetworkLayer net;    -  Inherited from Base_Protocol
  private int next_frame_to_send;
  private Frame last_frame_sended;
  private Frame oldest_non_confirmed_frame;

  private String[] buffer = new String[sim.get_max_sequence() + 1]; // vai enchendo enquanto não houver ack    
  private int bufferSize = 0;

  private int max_tramas_sem_ack = sim.get_send_window(); //máximo que pode transmitir sem ack
  //Arrays.fill(array, 0);
  private String sending_buffer;
  private int frame_expected;

  /*necessário para implementar temporizador ack_timer, de maneira a poder enviar 
  a confirmação de receção de tramas de dados com o campo ack das tramas de dados 
  e com tramas ACK*/
  private Frame new_ack_frame;
}