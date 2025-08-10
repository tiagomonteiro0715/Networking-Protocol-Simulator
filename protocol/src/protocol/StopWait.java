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
import terminal.Terminal;

/**
 * Protocol 3 : Stop & Wait protocol
 * 
 * @author 63368
 */
public class StopWait extends Base_Protocol implements Callbacks {

  public StopWait(Simulator _sim, NetworkLayer _net) {
    super(_sim, _net); // Calls the constructor of Base_Protocol

    // Initialize here all variables
    next_frame_to_send = 0;
  }

  /**
   * Fetches the network layer for the next packet and starts it transmission
   * @return true is started data frame transmission, false otherwise
   */
  private void send_next_data_packet() {
    sending_buffer = net.from_network_layer();

    if (sending_buffer != null) { //Significa que a netowkr tem mais tramas para enviar

      if (sim.isactive_ack_timer()) {
        sim.cancel_ack_timer();
      }

      Frame frame = Frame.new_Data_Frame(next_frame_to_send /*seq*/ ,
        prev_seq(frame_expected), //pois é o anterior que recebeu. No simplx ignoramos isto
        /*o anterior do 0 na sequencia é 7. prev_seq(0) = */
        net.get_recvbuffsize() /* returns the buffer space available in the network layer - stop&waint them que ser sempre 2*/ ,
        sending_buffer);
      sim.to_physical_layer(frame, false /* do not interrupt an ongoing transmission*/ ); //mandar a sena
      next_frame_to_send = next_seq(next_frame_to_send);

    }
  }

  /**
   * CALLBACK FUNCTION: handle the beginning of the simulation event
   * @param time current simulation time
   */
  @Override
  public void start_simulation(long time) {
    sim.Log("\nStop&Wait Protocol\n\n");
    send_next_data_packet();
  }

  /**
   * CALLBACK FUNCTION: handle the end of Data frame transmission, start timer
   * @param time current simulation time
   * @param seq  sequence number of the Data frame transmitted
   */
  @Override
  public void handle_Data_end(long time, int seq) {
    sim.start_data_timer(seq);
  }

  /**
   * CALLBACK FUNCTION: handle the timer event; retransmit failed frames
   * @param time current simulation time
   * @param key  timer key (sequence number)
   */
  @Override
  public void handle_Data_Timer(long time, int key) {
    sim.Log(time + " Data Timeout\n");
    Frame frame = Frame.new_Data_Frame(key /*seq*/ ,
      prev_seq(frame_expected), //pois é o anterior que recebeu. No simplx ignoramos isto
      /*o anterior do 0 na sequencia é 7. prev_seq(0) = */
      net.get_recvbuffsize() /* returns the buffer space available in the network layer - stop&waint them que ser sempre 2*/ ,
      sending_buffer);
    sim.to_physical_layer(frame, false /* do not interrupt an ongoing transmission*/ ); //mandar a sena
  }

  /**
   * CALLBACK FUNCTION: handle the ack timer event; send ACK frame
   * @param time current simulation time
   */
  @Override
  public void handle_ack_Timer(long time) { //QUando não á mais tramas, força o envio do ultimo ACK. Para ultima trama
    if (Terminal.debug) {
      sim.Log(time + "Ack_timeout\n");
    }
    new_ack_frame = Frame.new_Ack_Frame(prev_seq(frame_expected), net.get_recvbuffsize());
    sim.to_physical_layer(new_ack_frame, false);
  }

  /**
   * CALLBACK FUNCTION: handle the reception of a frame from the physical layer
   * @param time current simulation time
   * @param frame frame received
   */
  @Override
  public void from_physical_layer(long time, Frame frame) {
    //Receiver

    //confirmação do recetor
    if (frame.kind() == Frame.DATA_FRAME) { // Se for trama de dados
      sim.start_ack_timer(); //Após receber trama de dados, começa logo ACK timer
      DataFrameIF dframe = frame; //Cria-se dframe para aceder a campos do dataframe(variavle de frame)
      if (dframe.seq() == frame_expected) { // check the sequence number
        if (net.to_network_layer(frame.info())) {
          frame_expected = next_seq(frame_expected);
        }

        //confirmação do emissor
        if (dframe.ack() == prev_seq(next_frame_to_send)) { //dframe.ack() - indice do ultimo trama que recebeu
          //dframe.ack() - valor do ACK enviado pelo emissoe
          //prev_seq(next_frame_to_send) - emissor á espera de algo
          sim.cancel_data_timer(dframe.ack());
          send_next_data_packet();
        }

      }
    }

    //Sender
    if (frame.kind() == Frame.ACK_FRAME) { // checks the frame kind
      AckFrameIF ackframe = frame; //Cria-se dframe para aceder a campos do dataframe(variavle de frame)
      if (ackframe.ack() == prev_seq(next_frame_to_send)) { //If it is the expected frame
        sim.cancel_data_timer(ackframe.ack());
        send_next_data_packet();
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
  private String sending_buffer;
  private int frame_expected;

  /*necessário para implementar temporizador ack_timer, de maneira a poder enviar 
  a confirmação de receção de tramas de dados com o campo ack das tramas de dados 
  e com tramas ACK*/
  private Frame new_ack_frame;

}