package com.crafthydro.dudetech;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.crafthydro.dudetech.databinding.ActivityMainBinding;
import com.crafthydro.dudetech.ui.main.SectionsPagerAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import org.eclipse.paho.client.mqttv3.MqttMessage;

import java.util.LinkedList;


public class MainActivity extends AppCompatActivity implements ServiceConnection {

    private ActivityMainBinding binding;
    protected TabLayout tabs;
    SectionsPagerAdapter sectionsPagerAdapter;
    //MQTTCom mqttCom;
    private MQTTService mqttService;
    private boolean mBound = false;
    private boolean running = true;
    protected LinkedList<MMessage> inboundMessageQueue = new LinkedList<MMessage>();
    protected LinkedList<MMessage> outboundMessageQueue = new LinkedList<MMessage>();


    @Override
    public void onServiceConnected(ComponentName className, IBinder service) {
        MQTTService.LocalBinder binder = (MQTTService.LocalBinder) service;
        mqttService = binder.getService(); // Get the service instance
        mBound = true;
        mqttService.setInboundMessageQueue(inboundMessageQueue);
    }

    @Override
    public void onServiceDisconnected(ComponentName arg0) {
        // Called when the connection with the service has been unexpectedly lost
        mBound = false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sectionsPagerAdapter = new SectionsPagerAdapter(this, getSupportFragmentManager());
        ViewPager viewPager = binding.viewPager;
        viewPager.setAdapter(sectionsPagerAdapter);
        tabs = binding.tabs;
        tabs.setupWithViewPager(viewPager);

//        mqttCom = new MQTTCom(tabs, sectionsPagerAdapter, this);
//        sectionsPagerAdapter.setMqttCom(mqttCom);
        FloatingActionButton fab = binding.sendButton;


        Intent mqttServiceIntent = new Intent(MainActivity.this, MQTTService.class);
        startService(mqttServiceIntent);
        bindService(mqttServiceIntent, this, Context.BIND_AUTO_CREATE);
        sectionsPagerAdapter.addFragment("GROW2", "DE-5D-A3-D2-83-BC.GROW2", outboundMessageQueue);
        sectionsPagerAdapter.addFragment("GROW3", "5A-5C-A3-0E-32-0D.GROW3", outboundMessageQueue);
        sectionsPagerAdapter.addFragment("GROW4", "5A-5C-A3-0E-32-0D.GROW4", outboundMessageQueue);
        //mqttService.addTab(RoomSettingsFragment.this);

        sectionsPagerAdapter.notifyDataSetChanged();
        fab.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                RoomSettingsFragment rsf = (RoomSettingsFragment) sectionsPagerAdapter.getItem(tabs.getSelectedTabPosition());
                rsf.publish();
            }
        });
        new Thread(new MessageLooper()).start();
    }

//    private void sendVals() {
//        int idx = tabs.getSelectedTabPosition();
//        RoomSettingsFragment rsf = (RoomSettingsFragment) sectionsPagerAdapter.getItem(idx);
//        float dayTemp = rsf.getDayTemp();
//        float dayRH = rsf.getDayRH();
//        float nightTemp = rsf.getNightTemp();
//        float nightRH = rsf.getNightRH();
//        String lightsOff = rsf.getLightsOffTime();
//        String lightsOn = rsf.getLightsOnTime();
//        String payload = String.format("{\n" +
//                "  \"default_setpoint\": %.1f, \n" +
//                "  \"rh_setpoint\": %.1f, \n" +
//                "  \"lightsoff_setpoint\": %.1f, \n" +
//                "  \"lightsoff_rh\": %.1f, \n" +
//                "  \"lightsoff_time\": %s, \n" +
//                "  \"lightson_time\": %s \n}", dayTemp, dayRH, nightTemp, nightRH, lightsOff, lightsOn);
//        //MqttMessage mm = new MqttMessage(payload.getBytes());
//        try {
//                    MqttMessage msg = new MqttMessage();
//                    msg.setPayload(payload.getBytes(StandardCharsets.UTF_8));
//                    msg.setQos(0);
//                    msg.setRetained(true);
//                    mqttService.publish(rsf.getTopic(), msg);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        int i = 0;
//    }

    private class MessageLooper implements Runnable {

        @Override
        public void run() {
            while(running)
            {
                int initialQueueSize = inboundMessageQueue.size();
                for(int x = 0; x < initialQueueSize; x++)
                {
                    MMessage m = inboundMessageQueue.removeFirst();
                    String topic = m.topic;
                    String msg = new String(m.message.getPayload());
                    if(topic.matches(".*GROW\\d"))
                    {
                        String roomName = topic.split("\\.")[1];
                        int numTabs = tabs.getTabCount();

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                int idx = -1;
                                for(int i = 0; i < numTabs; i++)
                                    if(tabs.getTabAt(i).getText().equals(roomName))
                                        idx = i;
                                if(idx == -1)
                                {
                                    sectionsPagerAdapter.addFragment(roomName, topic, outboundMessageQueue);
                                    idx = sectionsPagerAdapter.getCount() - 1;
                                }
                                sectionsPagerAdapter.populate(msg, idx);
                                sectionsPagerAdapter.notifyDataSetChanged();

                            }
                        });
                        //client.unsubscribe(topic);
                    }
                    else if(topic.matches(".*GROW\\d.ACSTATE") && msg.length() > 2)
                    {
                        int idx = topic.indexOf("GROW");
                        String roomName = topic.substring(idx,idx+5);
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
                        if(!found)
                            inboundMessageQueue.addLast(m);
                        //sectionsPagerAdapter.getItem().getText()
                    }
                    else if(topic.matches(".*GROW\\d.DHSTATE") && msg.length() > 2) {
                        int idx = topic.indexOf("GROW");
                        String roomName = topic.substring(idx, idx + 5);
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
                        if (!found)
                            inboundMessageQueue.addLast(m);
                    }
                }
                initialQueueSize = outboundMessageQueue.size();
                for(int x = 0; x < initialQueueSize; x++)
                {
                    MMessage m = outboundMessageQueue.removeFirst();
                    mqttService.publish(m.topic, m.message);
                }
            }
        }
    }

    public static class MMessage{
        String topic;
        MqttMessage message;

        MMessage(String t, MqttMessage m)
        {
            topic = t;
            message = m;
        }
    }
}