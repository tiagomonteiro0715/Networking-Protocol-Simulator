/*
 * Sistemas de Telecomunicacoes 
 *          2022/2023
 */
package protocol;

import simulator.AckFrameIF;
import simulator.DataFrameIF;
import terminal.Simulator;
import simulator.Frame;
import terminal.NetworkLayer;

/**
 * Protocol 2 : Simplex Sender protocol which does not receive frames
 * 
 * @author 63368
 */
public class Simplex_snd extends Base_Protocol implements Callbacks {

  public Simplex_snd(Simulator _sim, NetworkLayer _net) {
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
      next_frame_to_send = next_seq(next_frame_to_send);
    }
  }

  /**
   * CALLBACK FUNCTION: handle the beginning of the simulation event
   * @param time current simulation time
   */
  @Override
  public void start_simulation(long time) {
    sim.Log("\nSimplex Sender Protocol\n\tOnly send data!\n\n");
    send_next_data_packet();
  }

  /**
   * CALLBACK FUNCTION: handle the end of Data frame transmission, start timer
   * @param time current simulation time
   * @param seq  sequence number of the Data frame transmitted
   */
  @Override
  public void handle_Data_end(long time, int seq) {
    // Do nothing
  }

  /**
   * CALLBACK FUNCTION: handle the data timer event; retransmit failed frames
   * @param time current simulation time
   * @param key   timer key (sequence number)  
   */
  @Override
  public void handle_Data_Timer(long time, int key) {
    sim.Log(time + " Data Timeout\n");
    send_next_data_packet();
  }

  /**
   * CALLBACK FUNCTION: handle the ack timer event; send ACK frame
   * @param time current simulation time
   */
  @Override
  public void handle_ack_Timer(long time) {
    sim.Log(time + " ACK Timeout - ignored\n");
  }

  /**
   * CALLBACK FUNCTION: handle the reception of a frame from the physical layer
   * @param time current simulation time
   * @param frame frame received
   */
  @Override
  public void from_physical_layer(long time, Frame frame) {
    sim.Log(time + " protocol Simplex_snd received: " + frame.toString() + " - not expected\n");
    if (frame.kind() == Frame.ACK_FRAME) { // checks the frame kind
      if (frame.ack() == prev_seq(next_frame_to_send)) { // check the sequence number
        sim.cancel_data_timer(prev_seq(next_frame_to_send));
        if (net.has_more_packets_to_send()) { //verificar se ha mais pacotes a enviar
          send_next_data_packet(); //envia o proximo pacote
        }
      }
    }
  }

  /**
   * CALLBACK FUNCTION: handle the end of the simulation
   * @param time current simulation time
   */
  @Override
  public void end_simulation(long time) {
    sim.Log("Stopping simulation\n");
  }

  /* Variables */

  /**
   * Reference to the simulator (Terminal), to get the configuration and send commands
   */
  //final Simulator sim;  -  Inherited from Base_Protocol

  /**
   * Reference to the network layer, to send a receive packets
   */
  //final NetworkLayer net;    -  Inherited from Base_Protocol

  /**
   * Sequence number of the next data frame
   */
  private int next_frame_to_send;

  /**
   * Sending buffer
   */
  private String sending_buffer;
}