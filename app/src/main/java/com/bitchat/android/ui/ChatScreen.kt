package com.bitchat.android.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bitchat.android.model.BitchatMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val connectedPeers by viewModel.connectedPeers.collectAsStateWithLifecycle()
    val peerNicknames by viewModel.peerNicknames.collectAsStateWithLifecycle()
    val selectedPrivatePeer by viewModel.selectedPrivateChatPeer.collectAsStateWithLifecycle()
    val privateChats by viewModel.privateChats.collectAsStateWithLifecycle()
    var messageText by remember { mutableStateOf(TextFieldValue("")) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (selectedPrivatePeer != null) {
                            peerNicknames[selectedPrivatePeer] ?: selectedPrivatePeer!!
                        } else {
                            "BLE Contacts"
                        }
                    )
                },
                navigationIcon = {
                    if (selectedPrivatePeer != null) {
                        IconButton(onClick = { viewModel.endPrivateChat() }) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (selectedPrivatePeer == null) {
            PeerList(
                peers = connectedPeers,
                nicknames = peerNicknames,
                onPeerClick = { peerId -> viewModel.startPrivateChat(peerId) },
                modifier = Modifier.padding(padding)
            )
        } else {
            val messages = privateChats[selectedPrivatePeer] ?: emptyList()
            Column(modifier = Modifier.padding(padding).fillMaxSize()) {
                MessagesList(
                    messages = messages,
                    modifier = Modifier.weight(1f)
                )
                ChatInput(
                    messageText = messageText,
                    onMessageChange = { messageText = it },
                    onSendClick = {
                        if (messageText.text.isNotBlank()) {
                            viewModel.sendMessage(messageText.text)
                            messageText = TextFieldValue("")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PeerList(peers: List<String>, nicknames: Map<String, String>, onPeerClick: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier) {
        items(peers) { peerId ->
            PeerListItem(
                peerId = peerId,
                nickname = nicknames[peerId] ?: peerId,
                onPeerClick = { onPeerClick(peerId) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeerListItem(peerId: String, nickname: String, onPeerClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(nickname) },
        supportingContent = { Text(peerId) },
        modifier = Modifier.clickable(onClick = onPeerClick)
    )
}

// Simplified MessagesList and MessageItem
@Composable
fun MessagesList(messages: List<BitchatMessage>, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.padding(8.dp)) {
        items(messages) { message ->
            MessageItem(message)
        }
    }
}

@Composable
fun MessageItem(message: BitchatMessage) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = message.sender, style = MaterialTheme.typography.titleSmall)
        Text(text = message.content, style = MaterialTheme.typography.bodyMedium)
    }
}

// Simplified ChatInput
@Composable
fun ChatInput(messageText: TextFieldValue, onMessageChange: (TextFieldValue) -> Unit, onSendClick: () -> Unit) {
    Row(modifier = Modifier.padding(8.dp)) {
        OutlinedTextField(
            value = messageText,
            onValueChange = onMessageChange,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(onClick = onSendClick) {
            Text("Send")
        }
    }
}
