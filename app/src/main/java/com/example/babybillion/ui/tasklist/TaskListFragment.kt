package com.example.babybillion.ui.tasklist

import com.example.babybillion.R
import com.example.babybillion.ui.TaskViewModel
import com.example.babybillion.ui.UiState
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.example.babybillion.databinding.FragmentTaskListBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TaskListFragment : Fragment() {
    private val vm: TaskViewModel by activityViewModels()
    private lateinit var adapter: TaskAdapter

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!  // safe accessor

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setHasOptionsMenu(true)

        adapter = TaskAdapter(
            onToggleDone = { vm.toggleDone(it) },
            onDelete = { vm.deleteTask(it) },
            onEdit = {
                val action = R.id.action_to_add_edit
                // simple navigate to add-edit; pass id if needed via safe args (omitted for brevity)
                findNavController().navigate(action)
            }
        )
        binding.recycler.adapter = adapter

        vm.tasks.observe(viewLifecycleOwner, Observer { list ->
            adapter.submitList(list)
            if (list.isEmpty()) {
                // show empty state (Toast / view) — for brevity using Toast
            }
        })

        vm.uiState.observe(viewLifecycleOwner, Observer { state ->
            when (state) {
                is UiState.Loading -> { /* show progress */ }
                is UiState.Error -> Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                else -> {}
            }
        })

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_to_add_edit)
        }

        // toolbar sync btn handled via menu
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.menu_task_list, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when(item.itemId) {
            R.id.action_sync -> {
                vm.syncFromNetwork()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
