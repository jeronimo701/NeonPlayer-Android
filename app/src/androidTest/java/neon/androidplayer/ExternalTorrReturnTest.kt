package neon.androidplayer

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.net.ServerSocket

@RunWith(AndroidJUnit4::class)
class ExternalTorrReturnTest {
    @Test fun readyExternalServerReturnsToNeonAndRunsContinuationOnce():Unit=runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val scenario=ActivityScenario.launch(MainActivity::class.java)
        var owner:MainActivity?=null
        try {
            var completed=0
            scenario.onActivity{a->
                owner=a
                val launch=Intent().setComponent(ComponentName(context.packageName+".test",FakeTorrServeActivity::class.java.name)).putExtra("port",18990)
                val continuation:()->Unit={completed++}
                MainActivity::class.java.getDeclaredMethod("awaitExternalTorr",Connection::class.java,kotlin.jvm.functions.Function0::class.java,Intent::class.java).apply{isAccessible=true}.invoke(a,Connection("TorrServer","http://127.0.0.1:18990",18990),continuation,launch)
            }
            withTimeout(20000){while(completed==0)delay(100)}
            scenario.onActivity{assertTrue(it.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))}
            delay(400);assertEquals(1,completed)
        }finally{
            InstrumentationRegistry.getInstrumentation().runOnMainSync{owner?.finish()}
            delay(500);scenario.close()
        }
    }
}
