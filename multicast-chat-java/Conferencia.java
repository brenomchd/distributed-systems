import java.net.*;
import java.io.*;
import java.util.*;

/**
 * Conferencia de grupo, varias pessoas unem-se ao grupo para trocar mensagens
 * args[1] endereço de multicast.  Ex: 224.225.226.227
 * args[2] porta                   Ex: 6868
 * args[3] identificador da pessoa Ex: Oliva
 **/

class Envia implements Runnable {
    private Conferencia c;
    
    Envia(Conferencia conf) {
        c = conf;
    }
    private String obterMensagem() {
        BufferedReader rdr = new BufferedReader(new InputStreamReader(System.in));
        String s="";
        //System.out.println("Tecle mensagem ou enter=fim? ");
        try {
            s = new String(rdr.readLine());
        } catch (IOException e) {
            System.out.println(c.nome + ": estou com problemas :-/");
        }
        if (s.length()>0)
            return(c.nome + ": " + s);
        else
            return s;
    }
    
    public void run() {
        // envia saudação
        String msg = new String(c.nome + ": Ola a todos, cheguei!!!");
        DatagramPacket dtgrm = new DatagramPacket(msg.getBytes(), msg.length(), c.ipGrupo, c.porta);
        try {
            c.s.send(dtgrm);
        } catch (IOException e) {
            System.out.println("!!!Envia: " + e.getMessage());
        }
        // envia mensagem lida do teclado
        msg = new String(obterMensagem());
        while (msg.length() > 0) {
            dtgrm = new DatagramPacket(msg.getBytes(), msg.length(), c.ipGrupo, c.porta);
            try {
                c.s.send(dtgrm);
            } catch (IOException e) {
                System.out.println("!!!Envia: " + e.getMessage());
            }
            msg = obterMensagem();
        }
    }
}

class Recebe implements Runnable {
    private Conferencia c;
    Recebe(Conferencia conf) {
        c = conf;
    }
    public void run() {
        // Recebe mensagens
        while (true) {
            byte[] buf = new byte[256];
            DatagramPacket recebido = new DatagramPacket(buf, buf.length);
            try {
                c.s.setSoTimeout(60000); // se não receber nada em 60s, encerra o programa
            } catch (SocketException e) {
                System.out.println("!!!Recebe: " + e.getMessage());
            }
            try {
                c.s.receive(recebido);
            } catch (SocketTimeoutException e) {
                System.out.println("\n!!!INATIVIDADE... encerrado por timeout");
                break;
            } catch (IOException e) {
                System.out.println("!!!Recebe: " + e.getMessage());
            } 
            String str = new String(recebido.getData());
            System.out.println("(" + recebido.getAddress().getHostAddress() +
                    ":" + recebido.getPort() + ") << " + str.trim());
     
        }
    }
}

public class Conferencia {
    int porta = 6789;
    InetAddress ipGrupo;
    String nome;
    MulticastSocket s=null;
    
    private void deixarGrupo() {
        try {
            s.leaveGroup(ipGrupo);
            if (s!=null) s.close();
        } catch (IOException e) {
            System.out.println("!!!deixarGrupo: " + e.getMessage());
        }
    }
    
    /*
     * Construtora
     */
    public Conferencia(String args[]) {
        try {
            porta = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.out.println("!!! Numero de porta invalido. Assumi porta padrao: " + porta);
        }
        // junta-se a um grupo de Multicast e envia saudacoes
        nome = new String(args[2]);
        
        try {
            ipGrupo = InetAddress.getByName(args[0]);
            s = new MulticastSocket(porta);
            s.joinGroup(ipGrupo);
        } catch (SocketException e) {
            System.out.println("!!!" + e.getMessage());
        } catch (IOException e) {
            System.out.println("!!!" + e.getMessage());
        }
    }
    
    public static void main(String args[]) {
        
        if (args.length < 3) {
            System.out.println("!!!Fornecer argumentos: <IP grupo multicast> <porta> <seu nome>");
            System.exit(1);
        }
        System.out.println("Args: " + args[0] + " " + args[1] + " " + args[2]);
        Conferencia c = new Conferencia(args);
        Thread envia = new Thread(new Envia(c));
        Thread recebe = new Thread(new Recebe(c));
        envia.start();
        recebe.start();
        try {
            envia.join();
            recebe.join();
        } catch (InterruptedException e) {
            System.out.println("!!!Join: " + e.getMessage());
        } finally {
            c.deixarGrupo();
        }
    }
}