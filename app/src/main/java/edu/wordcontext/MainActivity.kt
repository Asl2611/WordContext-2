package edu.wordcontext

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Room
import edu.wordcontext.data.*
import edu.wordcontext.ui.*

class WordApp : Application() {
    val repository by lazy {
        val db = Room.databaseBuilder(this, WordDatabase::class.java, "learning.db").build()
        StudyRepository(db, OnlineDictionary())
    }
}

class MainActivity : ComponentActivity() {
    private val study: StudyViewModel by viewModels {
        viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WordApp
                StudyViewModel(app.repository)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { WordTheme { WordContext(study) } }
    }
}
