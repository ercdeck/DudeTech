package com.crafthydro.dudetech;


import androidx.fragment.app.Fragment;

import com.crafthydro.dudetech.ui.main.SectionsPagerAdapter;
import com.google.android.material.tabs.TabLayout;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.LinkedList;
import java.util.Timer;
import java.util.TimerTask;


public class MQTTCom extends Fragment
{
    MqttClient client;
    TabLayout tabs;
    SectionsPagerAdapter sectionsPagerAdapter;
    MainActivity main;
    LinkedList<String> acStateMsgList;
    LinkedList<String> roomNameList;
    LinkedList<String> dhStateMsgList;

    MqttConnectOptions mco;
    public MQTTCom(TabLayout t, SectionsPagerAdapter s, MainActivity m)
    {
        acStateMsgList = new LinkedList<>();
        roomNameList = new LinkedList<>();
        tabs = t;
        sectionsPagerAdapter = s;
        main = m;
        connect();
    }

    public void publish(String topic, MqttMessage m) {
        try {
            boolean connected = client.isConnected();
            if(connected)
                client.disconnect();
             client.connect(mco);
             client.publish(topic,m);
        } catch (MqttException e) {
             throw new RuntimeException(e);
        }
    }

    public void connect()
    {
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
            client.setCallback(new MQTTCom.MQReceiver());
            Thread.sleep(5000);
            //client.subscribe("#");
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

    @Override
    public void onDestroy(){
        super.onDestroy();
    }

    public void onStop(){
        super.onStop();
    }

    protected class MQReceiver implements MqttCallback
    {
        @Override
        public void connectionLost(Throwable cause) {

        }

        @Override
        public void messageArrived(String topic, MqttMessage message) throws Exception {

            if(topic.matches(".*GROW\\d"))
            {
                String msg = new String(message.getPayload());

                String roomName = topic.split("\\.")[1];
                int numTabs = tabs.getTabCount();
                for(int i = 0; i < numTabs; i++)
                    if(tabs.getTabAt(i).getText().equals(roomName))
                        return;
                main.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        //sectionsPagerAdapter.addFragment(roomName, topic, );
                        sectionsPagerAdapter.populate(msg, sectionsPagerAdapter.getCount()-1);
                        sectionsPagerAdapter.notifyDataSetChanged();

                    }
                });
                //client.unsubscribe(topic);
            }
            else if(topic.matches(".*GROW\\d.ACSTATE"))
            {
                int idx = topic.indexOf("GROW");
                String roomName = topic.substring(idx,idx+5);
                String msg = new String(message.getPayload());
                boolean found = false;
                for(int i = 0; i < sectionsPagerAdapter.getCount(); i++)
                {
                    RoomSettingsFragment rsf = (RoomSettingsFragment)sectionsPagerAdapter.getItem(i);
                    String pageTitle = rsf.getTitle().toString();
                    if(pageTitle.compareTo(roomName) == 0) {
                        rsf.setACState(msg);
                        found = true;
                        break;
                    }
                }
                if(!found) {
                    acStateMsgList.add(msg);
                    if(!roomNameList.contains(roomName))roomNameList.add(roomName);
                    TimerTask task = new TimerTask() {
                        public void run() {
                            int idx = topic.indexOf("GROW");
                            String roomName = topic.substring(idx,idx+5);
                            String msg = new String(message.getPayload());
                            boolean found = false;
                            for(int i = 0; i < sectionsPagerAdapter.getCount(); i++)
                            {
                                RoomSettingsFragment rsf = (RoomSettingsFragment)sectionsPagerAdapter.getItem(i);
                                String pageTitle = rsf.getTitle().toString();
                                if(pageTitle.compareTo(roomName) == 0) {
                                    rsf.setACState(msg);
                                    found = true;
                                    break;
                                }
                        }
                    }};
                    Timer timer = new Timer("Timer");

                    long delay = 10000L;
                    timer.schedule(task, delay);
                }
                else{

                }
                //sectionsPagerAdapter.getItem().getText()
            }
            else if(topic.matches(".*GROW\\d.DHSTATE")) {
                int idx = topic.indexOf("GROW");
                String roomName = topic.substring(idx, idx + 5);
                String msg = new String(message.getPayload());
                boolean found = false;
                for (int i = 0; i < sectionsPagerAdapter.getCount(); i++) {
                    RoomSettingsFragment rsf = (RoomSettingsFragment) sectionsPagerAdapter.getItem(i);
                    String pageTitle = rsf.getTitle().toString();
                    if (pageTitle.compareTo(roomName) == 0) {
                        rsf.setDHState(msg);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    //dhStateMsgList.add(msg);
                    if(!roomNameList.contains(roomName))roomNameList.add(roomName);
                    TimerTask task = new TimerTask() {
                        public void run() {
                            int idx = topic.indexOf("GROW");
                            String roomName = topic.substring(idx,idx+5);
                            String msg = new String(message.getPayload());
                            boolean found = false;
                            for(int i = 0; i < sectionsPagerAdapter.getCount(); i++)
                            {
                                RoomSettingsFragment rsf = (RoomSettingsFragment)sectionsPagerAdapter.getItem(i);
                                String pageTitle = rsf.getTitle().toString();
                                if(pageTitle.compareTo(roomName) == 0) {
                                    rsf.setDHState(msg);
                                    found = true;
                                    break;
                                }
                            }
                        }};
                    Timer timer = new Timer("Timer");

                    long delay = 10000L;
                    timer.schedule(task, delay);
                }
            }
            else
            {
                client.unsubscribe(topic);
            }
            if(sectionsPagerAdapter.getCount()>=3)
            {
                client.disconnect();
                for(int j = 0; j < acStateMsgList.size(); j++)
                {
                    for(int i = 0; i < sectionsPagerAdapter.getCount(); i++)
                    {
                        RoomSettingsFragment rsf = (RoomSettingsFragment)sectionsPagerAdapter.getItem(i);
                        String pageTitle = rsf.getTitle().toString();
                        if(pageTitle.compareTo(roomNameList.get(j)) == 0) {
                            rsf.setACState(acStateMsgList.get(j));
                            break;
                        }
                    }
                }
            }
        }

        @Override
        public void deliveryComplete(IMqttDeliveryToken token) {

        }
    }
}
