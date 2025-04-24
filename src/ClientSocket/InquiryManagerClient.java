package ClientSocket;

import ClientServer.*;
import Data.*;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;

public class InquiryManagerClient {
    private Socket connectToServer;
    Scanner scanner = new Scanner(System.in);

    public InquiryManagerClient(String host,int port) {
        try {
            connectToServer = new Socket(host, port);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void execut() {
        System.out.println("Press 1 to view Inquiry, 2 to add a Inquiry, 3 to finish...");
        int choose = scanner.nextInt();
        while (choose != 3) {
            RequestData request=null;
            ResponseData response=null;
            switch (choose) {
                case 1:
                    request = new RequestData(InquiryManagerActions.ALL_INQUIRY);
                    break;
                case 2:
                    List<Object> list = null;
                    list.add(addInquiry());
                    if (list == null)
                        request = new RequestData(InquiryManagerActions.ADD_INQUIRY);
                    else
                        request = new RequestData(InquiryManagerActions.ADD_INQUIRY, list);
                    break;
                default:
                    System.out.println("error - try again");
                    break;
            }
            if(request!=null){
                try {
                    sendRequestToServer(request);
                    response = ReceivingResponseFromServer();
                } catch (IOException e) {
                    response=new ResponseData(ResponseStatus.FAIL,e.getMessage(),e);
                } catch (ClassNotFoundException e) {
                    response=new ResponseData(ResponseStatus.FAIL,e.getMessage(),e);
                }finally {
                    System.out.println(response.getMessage());
                    System.out.println(response.getResult());
                }
            }
            System.out.println("Press 1 to view Inquiry, 2 to add a Inquiry, 3 to finish...");
            choose = scanner.nextInt();
        }

    }

    private ResponseData ReceivingResponseFromServer() throws IOException, ClassNotFoundException {
        ObjectInputStream objectInputStream=new ObjectInputStream(connectToServer.getInputStream());
        return (ResponseData) objectInputStream.readObject();
    }

    private void sendRequestToServer(RequestData request) throws IOException {
        ObjectOutputStream objectOutputStream=new ObjectOutputStream(connectToServer.getOutputStream());
        objectOutputStream.writeObject(request);
        objectOutputStream.flush();
    }

    private Inquiry addInquiry() {
        Inquiry inquiry = null;
        while (inquiry != null) {
            System.out.println("Please choose the type of inquiry:");
            System.out.println("1 - Question");
            System.out.println("2 - Request");
            System.out.println("3 - Complaint");
            int choose = scanner.nextInt();
            switch (choose) {
                case 1:
                    inquiry = new Question();
                    break;
                case 2:
                    inquiry = new Request();
                    break;
                case 3:
                    inquiry = new Complaint();
                default:
                    System.out.println("error , try again");
                    break;
            }
        }
        return inquiry;
    }


}
