package com.crafthydro.dudetech;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import androidx.annotation.Nullable;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.LinkedList;

public class MQTTService extends Service {

    MqttClient client;
    // Binder given to clients.
    private final IBinder binder = new LocalBinder();

    private LinkedList<MainActivity.MMessage> inboundMessageQueue = new LinkedList<MainActivity.MMessage>();
    public void publish(String topic, MqttMessage m) {
        try {
            client.publish(topic,m);
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
    }

    public void setInboundMessageQueue(LinkedList<MainActivity.MMessage> queue)
    {
        if(inboundMessageQueue != null)
            queue.addAll(inboundMessageQueue);
        inboundMessageQueue = queue;
    }

    /**
     * Class used for the client Binder.  Because we know this service always
     * runs in the same process as its clients, we don't need to deal with IPC.
     */
    public class LocalBinder extends Binder {
        MQTTService getService() {
            // Return this instance of LocalService so clients can call public methods.
            return MQTTService.this;
        }
    }
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        // One-time setup
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Run background task in a separate thread
        new Thread(new Runnable() {
            public void run() {
                connect();;
            }
        }).start();
        return START_STICKY; // Service will be restarted if killed
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            client.disconnect();
        } catch (MqttException e) {
            throw new RuntimeException(e);
        }
    }

    public MqttClient getClient() {
        return client;
    }

    public void connect()
    {
        MqttConnectOptions mco;
        String clientID = MqttClient.generateClientId();
        try
        {
            client = new MqttClient("tcp://crafthydroponic.tplinkdns.com:1883", clientID, new MemoryPersistence());
            mco = new MqttConnectOptions();
            mco.setAutomaticReconnect(true);
            mco.setCleanSession(true);
            mco.setConnectionTimeout(99);
            mco.setUserName("craft");
            mco.setPassword("wiidwizard864".toCharArray());//mco.setPassword("hydrocraft901".toCharArray());
            client.connect(mco);
            client.setCallback(new MQReceiver());
            //Thread.sleep(5000);
            client.subscribe("DE-5D-A3-D2-83-BC.GROW2",1);
            client.subscribe("DE-5D-A3-D2-83-BC.GROW2.ACSTATE",1);
            client.subscribe("DE-5D-A3-D2-83-BC.GROW2.DHSTATE",1);
            client.subscribe("5A-5C-A3-0E-32-0D.GROW3",1);
            client.subscribe("5A-5C-A3-0E-32-0D.GROW3.ACSTATE",1);
            client.subscribe("5A-5C-A3-0E-32-0D.GROW3.DHSTATE",1);
            client.subscribe("5A-5C-A3-0E-32-0D.GROW4",1);
            client.subscribe("5A-5C-A3-0E-32-0D.GROW4.ACSTATE",1);
            client.subscribe("5A-5C-A3-0E-32-0D.GROW4.DHSTATE",1);


        }catch(Exception e)
        {
            String exception = e.getLocalizedMessage();
        }
    }

    public void reconnect()
    {
        if(client.isConnected())
        {
            try {
                client.disconnect();
            } catch (MqttException e) {
                throw new RuntimeException(e);
            }
            this.connect();
        }
    }

    protected class MQReceiver implements MqttCallback
    {
        @Override
        public void connectionLost(Throwable cause) {
            connect();
        }

        @Override
        public void messageArrived(String topic, MqttMessage message) throws Exception {
            inboundMessageQueue.add(new MainActivity.MMessage(topic, message));
        }

        @Override
        public void deliveryComplete(IMqttDeliveryToken token) {

        }

    }
}
