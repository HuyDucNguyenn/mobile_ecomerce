package com.example.myfirstapplication;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

import androidx.core.content.ContextCompat;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {
    @Test
    public void useAppContext() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.myfirstapplication", appContext.getPackageName());
    }

    @Test
    public void addingItemBroadcastsCartUpdate() throws InterruptedException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        CountDownLatch received = new CountDownLatch(1);
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                received.countDown();
            }
        };
        ContextCompat.registerReceiver(context, receiver,
                new IntentFilter(CartDatabaseHelper.ACTION_CART_UPDATED),
                ContextCompat.RECEIVER_NOT_EXPORTED);
        try (CartDatabaseHelper db = new CartDatabaseHelper(context)) {
            long id = db.insertCartItem(UUID.randomUUID().toString(), 1, 0, 1);
            assertTrue(id > 0);
            try {
                assertTrue(received.await(5, TimeUnit.SECONDS));
            } finally {
                db.deleteCartItem((int) id);
            }
        } finally {
            context.unregisterReceiver(receiver);
        }
    }
}
