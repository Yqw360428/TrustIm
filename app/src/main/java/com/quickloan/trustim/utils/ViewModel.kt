package com.quickloan.trustim.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ViewModel : ViewModel() {

    private fun launch(block : suspend ()->Unit){
        viewModelScope.launch{
            block.invoke()
        }
    }
}