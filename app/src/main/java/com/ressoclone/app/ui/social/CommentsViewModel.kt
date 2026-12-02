package com.ressoclone.app.ui.social

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ressoclone.app.data.model.Comment
import com.ressoclone.app.domain.usecase.AddComment
import com.ressoclone.app.domain.usecase.GetComments
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommentsViewModel @Inject constructor(
    private val getComments: GetComments,
    private val addComment: AddComment
) : ViewModel() {

    private val _comments = MutableStateFlow(emptyList<Comment>())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    init {
        // Will be populated when trackId is known
    }

    fun loadComments(trackId: String) {
        viewModelScope.launch {
            getComments.invoke(trackId).collect { comments ->
                _comments.value = comments
            }
        }
    }

    fun addComment(text: String) {
        val newComment = Comment(
            id = java.util.UUID.randomUUID().toString(),
            trackId = "",
            userId = "user_1",
            userName = "You",
            userAvatar = null,
            text = text
        )
        viewModelScope.launch {
            addComment.invoke(newComment).collect { comment ->
                _comments.value = _comments.value + listOf(comment)
            }
        }
    }
}
